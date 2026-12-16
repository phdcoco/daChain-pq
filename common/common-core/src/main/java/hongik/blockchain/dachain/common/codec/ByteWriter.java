package hongik.blockchain.dachain.common.codec;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;

// Big Endian
public final class ByteWriter {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();

    public ByteWriter writeByte(final int value) {
        if (value < 0 || value > 0xFF) {
            throw new IllegalArgumentException("byte 범위(0~255)를 벗어났습니다: " + value);
        }
        out.write(value);
        return this;
    }

    public ByteWriter writeInt(final int value) {
        out.write(value >>> 24);
        out.write(value >>> 16);
        out.write(value >>> 8);
        out.write(value);
        return this;
    }

    public ByteWriter writeLong(final long value) {
        writeInt((int) (value >>> 32));
        writeInt((int) value);
        return this;
    }

    // 해시처럼 길이가 형식으로 정해진 필드는 길이 접두사 없이 그대로 사용.
    public ByteWriter writeFixed(final byte[] bytes, final int length) {
        if (bytes.length != length) {
            throw new IllegalArgumentException(
                    "고정 길이 필드의 길이가 맞지 않습니다: 기대 " + length + ", 실제 " + bytes.length);
        }

        out.writeBytes(bytes);
        return this;
    }

    // 공개키, 서명처럼 길이가 달라질 수 있는 필드는 길이 4바이트 + 내용으로 구성
    public ByteWriter writeBytes(final byte[] bytes) {
        if (bytes.length > ByteFormat.MAX_VARIABLE_LENGTH) {
            throw new IllegalArgumentException("가변 길이 필드가 최대 크기를 넘었습니다: " + bytes.length);
        }
        writeInt(bytes.length);
        out.writeBytes(bytes);
        return this;
    }

    public ByteWriter writeString(final String value) {
        try {
            ByteBuffer encoded = StandardCharsets.UTF_8.newEncoder() // 기본 동작이 REPORT
                    .encode(CharBuffer.wrap(value));
            byte[] bytes = new byte[encoded.remaining()];
            encoded.get(bytes);
            return writeBytes(bytes);
        } catch (CharacterCodingException e) {
            throw new IllegalArgumentException("UTF-8로 표현할 수 없는 문자열입니다.", e);
        }
    }

    public byte[] toByteArray() {
        return out.toByteArray();
    }
}
