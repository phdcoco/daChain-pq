package hongik.blockchain.dachain.common.codec;

import hongik.blockchain.dachain.common.codec.exception.CodecErrorCode;
import hongik.blockchain.dachain.common.codec.exception.CodecException;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

// Big Endian
public final class ByteWriter {

    // 가변 필드 하나의 최대 크기. ML-DSA 서명도 들어갈 수 있도록 구성.
    static final int MAX_VARIABLE_LENGTH = 1 << 20;

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();

    public ByteWriter writeByte(final int value) {
        out.write(value); // 하위 8비트만 쓰임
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
            throw new CodecException(CodecErrorCode.FIXED_LENGTH_MISMATCH);
        }

        out.writeBytes(bytes);
        return this;
    }

    // 공개키, 서명처럼 길이가 달라질 수 있는 필드는 길이 4바이트 + 내용으로 구성
    public ByteWriter writeBytes(final byte[] bytes) {
        if (bytes.length > MAX_VARIABLE_LENGTH) {
            throw new CodecException(CodecErrorCode.INVALID_LENGTH);
        }
        writeInt(bytes.length);
        out.writeBytes(bytes);
        return this;
    }

    public ByteWriter writeString(final String value) {
        return writeBytes(value.getBytes(StandardCharsets.UTF_8));
    }

    public byte[] toByteArray() {
        return out.toByteArray();
    }
}
