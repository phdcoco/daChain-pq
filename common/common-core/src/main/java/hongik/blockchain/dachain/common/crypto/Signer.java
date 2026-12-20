package hongik.blockchain.dachain.common.crypto;

// 개인키를 가지고 서명을 수행한다. 개인키는 객체 내부에 캡슐화.
public interface Signer {

    // 자신의 공개키를 바이트 배열로 변환한다.
    byte[] publicKey();

    // message에는 txid 바이트를 넘긴다.
    byte[] sign(byte[] message);
}
