package hongik.blockchain.dachain.master;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** master 프로세스: 노드 질의 명령어와 채굴 보고 출력, 웹 대시보드. */
@SpringBootApplication
public class MasterApplication {

    public static void main(String[] args) {
        SpringApplication.run(MasterApplication.class, args);
    }
}
