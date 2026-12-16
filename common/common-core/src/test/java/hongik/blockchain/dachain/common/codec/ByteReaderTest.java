package hongik.blockchain.dachain.common.codec;

import hongik.blockchain.dachain.common.codec.exception.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ByteReaderTest {

    @Test
    @DisplayName("쓴 순서대로 읽으면 원래 값이 나온다")
    void readsBackWhatWasWritten() {

        byte[] hash = new byte[32];
        hash[0] = 7;
        byte[] bytes = new ByteWriter()
                .writeByte(0xFF)
                .writeInt(-1)
                .writeLong(0xFFFF_FFFFL) // 하위 int가 음수인 경우: 부호 확장 버그를 잡는다.
                .writeFixed(hash, 32)
                .writeString("자산-01")
                .toByteArray();

        ByteReader reader = ByteReader.of(bytes);

        assertEquals(0xFF, reader.readByte());
        assertEquals(-1, reader.readInt());
        assertEquals(0xFFFF_FFFFL, reader.readLong());
        assertArrayEquals(hash, reader.readFixed(32));
        assertEquals("자산-01", reader.readString());
        assertDoesNotThrow(reader::requireFullyConsumed);
    }

    @Test
    @DisplayName("바이트가 모자라면 실패한다")
    void rejectsTruncatedInput() {

        ByteReader reader = ByteReader.of(new byte[]{0, 0, 1});

        CodecException exception = assertThrows(CodecException.class, reader::readInt);

        assertEquals(CodecErrorCode.NOT_ENOUGH_BYTES, exception.getErrorCode());
    }

    @Test
    @DisplayName("길이 접두사가 음수면 실패한다")
    void rejectsNegativeLength() {

        ByteReader reader = ByteReader.of(new ByteWriter().writeInt(-1).toByteArray());

        CodecException exception = assertThrows(CodecException.class, reader::readBytes);

        assertEquals(CodecErrorCode.INVALID_LENGTH, exception.getErrorCode());
    }

    @Test
    @DisplayName("다 읽은 뒤 바이트가 남으면 실패한다")
    void rejectsTrailingBytes() {

        ByteReader reader = ByteReader.of(new ByteWriter().writeInt(1).writeByte(0).toByteArray());
        reader.readInt();

        CodecException exception = assertThrows(CodecException.class, reader::requireFullyConsumed);

        assertEquals(CodecErrorCode.TRAILING_BYTES, exception.getErrorCode());
    }

    @Test
    @DisplayName("UTF-8이 아닌 문자열은 실패한다")
    void rejectsInvalidUtf8() {

        byte[] malformed = {(byte) 0xC3, (byte) 0x28}; // 두 번째 바이트가 이어지는 바이트 형식이 아니다
        ByteReader reader = ByteReader.of(new ByteWriter().writeBytes(malformed).toByteArray());

        CodecException exception = assertThrows(CodecException.class, reader::readString);

        assertEquals(CodecErrorCode.INVALID_UTF8, exception.getErrorCode());
    }

    @Test
    @DisplayName("long을 읽다 실패하면 읽기 전 위치로 돌아간다")
    void restoresPositionWhenReadLongFails() {

        ByteReader reader = ByteReader.of(new ByteWriter().writeInt(7).toByteArray());

        assertThrows(CodecException.class, reader::readLong);

        assertEquals(7, reader.readInt());
    }

    @Test
    @DisplayName("길이 접두사가 잘못되어 실패하면 읽기 전 위치로 돌아간다")
    void restoresPositionWhenReadBytesFails() {

        ByteReader reader = ByteReader.of(new ByteWriter().writeInt(-1).toByteArray());

        assertThrows(CodecException.class, reader::readBytes);

        assertEquals(-1, reader.readInt());
    }

    @Test
    @DisplayName("UTF-8 검증에 실패하면 읽기 전 위치로 돌아간다")
    void restoresPositionWhenReadStringFails() {

        byte[] malformed = {(byte) 0xC3, (byte) 0x28};
        ByteReader reader = ByteReader.of(new ByteWriter().writeBytes(malformed).toByteArray());

        assertThrows(CodecException.class, reader::readString);

        assertArrayEquals(malformed, reader.readBytes());
    }

    @Test
    @DisplayName("readFixed에 음수 길이를 넘기면 호출 오류로 실패한다")
    void rejectsNegativeFixedLength() {

        ByteReader reader = ByteReader.of(new byte[4]);

        assertThrows(IllegalArgumentException.class, () -> reader.readFixed(-1));
    }
}