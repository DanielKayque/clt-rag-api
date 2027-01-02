package rag.api.clt;

import org.springframework.boot.SpringApplication;

public class TestCltApplication {

	public static void main(String[] args) {
		SpringApplication.from(CltApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
