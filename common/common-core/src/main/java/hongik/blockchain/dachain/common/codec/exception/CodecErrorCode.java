package hongik.blockchain.dachain.common.codec.exception;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
@Getter
public enum CodecErrorCode {
    NOT_ENOUGH_BYTES("CD-001", "읽을 바이트가 부족합니다."),
    INVALID_LENGTH("CD-002", "길이 접두사가 허용 범위를 벗어났습니다."),
    FIXED_LENGTH_MISMATCH("CD-003", "고정 길이 필드의 길이가 맞지 않습니다."),
    TRAILING_BYTES("CD-004", "읽고 남은 바이트가 있습니다."),
    INVALID_UTF8("CD-005", "UTF-8 형식이 아닌 문자열입니다."),
    ;

    private final String value;
    private final String message;
}
