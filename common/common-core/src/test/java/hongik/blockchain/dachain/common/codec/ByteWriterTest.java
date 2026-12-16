package hongik.blockchain.dachain.common.codec;

import java.util.Arrays;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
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

        assertThrows(IllegalArgumentException.class,
                () -> new ByteWriter().writeFixed(new byte[31], 32));
    }

    @ParameterizedTest
    @DisplayName("byte 범위(0~255)를 벗어난 값은 실패한다")
    @ValueSource(ints = {-1, 256})
    void rejectsByteOutOfRange(final int value) {

        assertThrows(IllegalArgumentException.class, () -> new ByteWriter().writeByte(value));
    }

    @Test
    @DisplayName("UTF-8로 표현할 수 없는 문자열은 실패한다")
    void rejectsUnpairedSurrogate() {

        assertThrows(IllegalArgumentException.class, () -> new ByteWriter().writeString("\uD800"));
    }

    @Test
    @DisplayName("가변 길이 필드가 최대 크기를 넘으면 실패한다")
    void rejectsOversizedVariableBytes() {

        byte[] oversized = new byte[ByteFormat.MAX_VARIABLE_LENGTH + 1];

        assertThrows(IllegalArgumentException.class, () -> new ByteWriter().writeBytes(oversized));
    }
}