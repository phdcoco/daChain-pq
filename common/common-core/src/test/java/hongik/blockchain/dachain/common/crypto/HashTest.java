package hongik.blockchain.dachain.common.crypto;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HashTest {

    @Test
    @DisplayName("SHA-256 표준 테스트 벡터와 일치한다")
    void matchesKnownVector() {

        Hash hash = Hash.sha256("I'mDohunRYU".getBytes(StandardCharsets.US_ASCII));

        assertEquals("c0674020ca23e6fb77bc70683a5614b424599a80443d8983b5c763a8455ecd66", hash.toHex());
    }

    @ParameterizedTest
    @DisplayName("32바이트가 아니면 생성에 실패한다")
    @ValueSource(ints = {0, 31, 33})
    void rejectsWrongLength(final int length) {

        assertThrows(IllegalArgumentException.class, () -> Hash.of(new byte[length]));
    }

    @Test
    @DisplayName("내용이 같으면 같은 해시로 본다")
    void equalsByContent() {

        byte[] bytes = new byte[Hash.LENGTH];
        bytes[0] = 1;

        assertEquals(Hash.of(bytes), Hash.of(bytes.clone()));
        assertEquals(Hash.of(bytes).hashCode(), Hash.of(bytes.clone()).hashCode());
    }

    @Test
    @DisplayName("생성에 쓴 배열이나 꺼낸 배열을 바꿔도 해시는 바뀌지 않는다")
    void isImmutable() {

        byte[] source = new byte[Hash.LENGTH];
        Hash hash = Hash.of(source);

        source[0] = 1;
        hash.toBytes()[1] = 1;

        assertEquals(Hash.ZERO, hash);
    }

    @Test
    @DisplayName("바이트를 부호 없는 수로 보고 비교한다")
    void comparesAsUnsigned() {

        byte[] high = new byte[Hash.LENGTH];
        high[0] = (byte) 0x80;
        byte[] low = new byte[Hash.LENGTH];
        low[0] = 0x7F;

        assertTrue(Hash.of(high).compareTo(Hash.of(low)) > 0);
    }
}
