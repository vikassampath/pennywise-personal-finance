package com.fintrack.savings.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.fintrack.savings.api.SavingsDtos.ContributionRequest;
import com.fintrack.savings.domain.SavingsContribution;
import com.fintrack.savings.domain.SavingsGoal;
import com.fintrack.savings.infrastructure.SavingsGoalRepository;
import com.fintrack.user.domain.AppUser;
import com.fintrack.user.infrastructure.AppUserRepository;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.containers.PostgreSQLContainer;

@SpringBootTest
@Testcontainers(disabledWithoutDocker=true)
class ConcurrentSavingsContributionIntegrationTests {
    @Container
    static PostgreSQLContainer<?> postgres=new PostgreSQLContainer<>("postgres:18.7")
        .withDatabaseName("finance_phase8")
        .withUsername("finance_test")
        .withPassword("test");

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",postgres::getJdbcUrl);
        registry.add("spring.datasource.username",() -> postgres.getUsername());
        registry.add("spring.datasource.password",() -> postgres.getPassword());
        registry.add("spring.flyway.clean-disabled",() -> "false");
    }

    @Autowired SavingsGoalService service;
    @Autowired SavingsGoalRepository goals;
    @Autowired AppUserRepository users;

    @Test
    void concurrentAddsAndWithdrawalKeepDatabaseStateConsistent() throws Exception {
        AppUser user=users.save(new AppUser("phase8-"+java.util.UUID.randomUUID()+"@example.com","hash","Phase 8"));
        SavingsGoal goal=goals.save(new SavingsGoal(user,"Concurrent goal","",new BigDecimal("100.00"),null));
        service.contribute(user.getId(),goal.getId(),new ContributionRequest(new BigDecimal("10.00"),"initial"),
            SavingsContribution.Type.ADD);
        CountDownLatch ready=new CountDownLatch(8),start=new CountDownLatch(1);
        ExecutorService pool=Executors.newFixedThreadPool(8);
        List<Future<Boolean>> futures=new ArrayList<>();
        for(int i=0;i<8;i++){
            final boolean withdrawal=i==7;
            futures.add(pool.submit(()->{
                ready.countDown();start.await();
                try{
                    service.contribute(user.getId(),goal.getId(),
                        new ContributionRequest(withdrawal?new BigDecimal("10.00"):new BigDecimal("10.00"),"concurrent"),
                        withdrawal?SavingsContribution.Type.WITHDRAW:SavingsContribution.Type.ADD);
                    return true;
                }catch(org.springframework.web.server.ResponseStatusException exception){
                    return false;
                }
            }));
        }
        ready.await();start.countDown();
        int successful=0;
        for(var future:futures)if(future.get())successful++;
        pool.shutdown();

        SavingsGoal persisted=goals.findById(goal.getId()).orElseThrow();
        assertThat(successful).isEqualTo(8);
        assertThat(persisted.getCurrentAmount()).isEqualByComparingTo("70.00");
        assertThat(persisted.getStatus()).isEqualTo(SavingsGoal.Status.ACTIVE);
    }
}
