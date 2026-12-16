package hongik.blockchain.dachain.common.codec;

import hongik.blockchain.dachain.common.codec.exception.CodecErrorCode;
import hongik.blockchain.dachain.common.codec.exception.CodecException;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class ByteReader {

    private final byte[] data;
    private int position;

    private ByteReader(final byte[] data) {
        this.data = data;
    }

    // 읽는 도중 호출한 쪽이 배열을 바꿔도 영향받지 않도록 복사한다.
    public static ByteReader of(final byte[] data) {
        return new ByteReader(data.clone());
    }

    public int readByte() {
        require(1);
        return data[position++] & 0xFF;
    }

    public int readInt() {
        require(Integer.BYTES);
        int value = ((data[position] & 0xFF) << 24)
                | ((data[position + 1] & 0xFF) << 16)
                | ((data[position + 2] & 0xFF) << 8)
                | (data[position + 3] & 0xFF);
        position += Integer.BYTES;
        return value;
    }

    public long readLong() {
        long high = readInt();
        long low = readInt() & 0xFFFFFFFFL; // 하위 int가 음수일 때 생기는 부호 확장 버그를 막는다.
        return (high << 32) | low;
    }

    public byte[] readFixed(final int length) {
        require(length);
        byte[] result = Arrays.copyOfRange(data, position, position + length);
        position += length;
        return result;
    }

    public byte[] readBytes() {
        int length = readInt();
        if (length < 0 || length > ByteWriter.MAX_VARIABLE_LENGTH) {
            throw new CodecException(CodecErrorCode.INVALID_LENGTH);
        }
        return readFixed(length);
    }

    // new String()은 깨진 바이트를 '?'로 바꿔버려서, 서로 다른 바이트가 같은 문자열이 될 수도 있다.
    public String readString() {
        byte[] bytes = readBytes();
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            // 깨진 문자열 거절.
            throw new CodecException(CodecErrorCode.INVALID_UTF8);
        }
    }

    // 객체 하나를 다 읽은 뒤 호출한다. 남는 바이트가 있으면 정규 형식이 아니다.
    public void requireFullyConsumed() {
        if (position != data.length) {
            throw new CodecException(CodecErrorCode.TRAILING_BYTES);
        }
    }

    private void require(final int length) {
        if (data.length - position < length) {
            throw new CodecException(CodecErrorCode.NOT_ENOUGH_BYTES);
        }
    }
}
