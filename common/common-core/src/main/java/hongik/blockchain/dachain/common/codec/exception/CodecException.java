package hongik.blockchain.dachain.common.codec.exception;

import lombok.Getter;

@Getter
public class CodecException extends RuntimeException {

    private final CodecErrorCode errorCode;

    public CodecException(final CodecErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
