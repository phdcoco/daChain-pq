package hongik.blockchain.dachain.common.codec;

import java.util.Arrays;

import hongik.blockchain.dachain.common.codec.exception.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ByteWriterTest {

    @Test
    @DisplayName("int는 빅엔디언 4바이트로 쓴다")
    void writesIntInBigEndian() {

        byte[] bytes = new ByteWriter().writeInt(0x01020304).toByteArray();

        assertArrayEquals(new byte[]{1, 2, 3, 4}, bytes);
    }

    @Test
    @DisplayName("가변 길이 바이트는 길이 4바이트를 앞에 붙인다")
    void prefixesVariableBytesWithLength() {

        byte[] bytes = new ByteWriter().writeBytes(new byte[]{9, 9}).toByteArray();

        assertArrayEquals(new byte[]{0, 0, 0, 2, 9, 9}, bytes);
    }

    @Test
    @DisplayName("길이 접두사 덕분에 경계만 다른 두 문자열 쌍은 다른 바이트가 된다")
    void distinguishesFieldBoundaries() {

        byte[] first = new ByteWriter().writeString("ab").writeString("c").toByteArray();
        byte[] second = new ByteWriter().writeString("a").writeString("bc").toByteArray();

        assertFalse(Arrays.equals(first, second));
    }

    @Test
    @DisplayName("고정 길이 필드의 길이가 다르면 실패한다")
    void rejectsFixedLengthMismatch() {

        CodecException exception = assertThrows(CodecException.class,
                () -> new ByteWriter().writeFixed(new byte[31], 32));

        assertEquals(CodecErrorCode.FIXED_LENGTH_MISMATCH, exception.getErrorCode());
    }
}