package orionpay.analytics.batch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class OrionpayAnalyticsBatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrionpayAnalyticsBatchApplication.class, args);
    }

}
