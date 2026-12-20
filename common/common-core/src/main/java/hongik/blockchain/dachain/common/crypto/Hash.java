package hongik.blockchain.dachain.common.crypto;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;

public final class Hash implements Comparable<Hash> {

    public static final int LENGTH = 32;
    // Genesis Block의 prevHash
    public static final Hash ZERO = new Hash(new byte[LENGTH]);

    // Thread 마다 하나씩 재사용
    private static final ThreadLocal<MessageDigest> SHA_256 = ThreadLocal.withInitial(Hash::newSha256);

    private final byte[] value;

    private Hash(final byte[] value) {
        this.value = value;
    }

    public static Hash of(final byte[] value) {
        if (value.length != LENGTH) {
            throw new IllegalArgumentException("해시는 " + LENGTH + "바이트여야 합니다: " + value.length);
        }
        return new Hash(value.clone());
    }

    public static Hash sha256(final byte[] data) {
        return new Hash(SHA_256.get().digest(data));
    }

    public byte[] toBytes() {
        return value.clone();
    }

    public String toHex() {
        return HexFormat.of().formatHex(value);
    }

    // 채굴 성공 여부를 판단하기 위한 비교 메서드
    @Override
    public int compareTo(final Hash other) {
        return Arrays.compareUnsigned(value, other.value);
    }

    @Override
    public boolean equals(final Object o) {
        return o instanceof Hash other && Arrays.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(value);
    }

    @Override
    public String toString() {
        return toHex();
    }

    private static MessageDigest newSha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
