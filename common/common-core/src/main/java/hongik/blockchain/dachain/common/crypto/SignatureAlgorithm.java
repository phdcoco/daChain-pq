package hongik.blockchain.dachain.common.crypto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
@Getter
public enum SignatureAlgorithm {
    SECP256K1(new Secp256k1Scheme()),
    ML_DSA_44(new MlDsaScheme()),
    HYBRID(new HybridScheme()),
    ;

    private final SignatureScheme scheme;
}
