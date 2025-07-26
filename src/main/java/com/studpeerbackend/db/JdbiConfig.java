package com.studpeerbackend.db;

import com.studpeerbackend.StudPeerBackendApplication;
import org.jdbi.v3.core.Handles;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.enums.EnumStrategy;
import org.jdbi.v3.core.enums.Enums;
import org.jdbi.v3.core.statement.Slf4JSqlLogger;
import org.jdbi.v3.core.statement.SqlStatements;
import org.jdbi.v3.spring.EnableJdbiRepositories;
import org.jdbi.v3.spring.SpringConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;

import javax.sql.DataSource;

@Configuration
@EnableJdbiRepositories(basePackageClasses = StudPeerBackendApplication.class)
public class JdbiConfig {

//    @Autowired
//    private JdbiJsonArgumentFactory jdbiJsonArgumentFactory;

    @Bean
    public Jdbi jdbi(DataSource dataSource) {
        var transactionAwareDataSourceProxy = new TransactionAwareDataSourceProxy(dataSource);
        var connectionFactory = new SpringConnectionFactory(transactionAwareDataSourceProxy);
        var jdbi = Jdbi.create(connectionFactory);

        jdbi.installPlugins();
        jdbi.getConfig(Enums.class).setEnumStrategy(EnumStrategy.BY_NAME);
        jdbi.getConfig(Handles.class).setForceEndTransactions(true);
        jdbi.getConfig(SqlStatements.class).setQueryTimeout(10);
        jdbi.setSqlLogger(new Slf4JSqlLogger());

        return jdbi;
    }
}
