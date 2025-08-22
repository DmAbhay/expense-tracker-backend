package com.krishna.config.db;



import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = "com.krishna.repository", // change to your repository package
        entityManagerFactoryRef = "expenseEntityManagerFactory",
        transactionManagerRef = "expenseTransactionManager"
)
public class ExpenseDataSourceConfig {

    @Bean(name = "expenseDataSource")
    public DataSource expenseDataSource() {
        return DataSourceBuilder.create()
                .url("jdbc:mysql://localhost:3306/utility")
                .username("root")
                .password("abc@123")
                .driverClassName("com.mysql.cj.jdbc.Driver")
                .build();
    }

    @Bean(name = "expenseEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean expenseEntityManagerFactory(
            @Qualifier("expenseDataSource") DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean factoryBean = new LocalContainerEntityManagerFactoryBean();
        factoryBean.setDataSource(dataSource);
        factoryBean.setPackagesToScan("com.krishna.entity"); // change to your entity package
        factoryBean.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        factoryBean.setJpaProperties(jpaProperties());
        return factoryBean;
    }

    @Bean(name = "expenseTransactionManager")
    public JpaTransactionManager expenseTransactionManager(
            @Qualifier("expenseEntityManagerFactory") LocalContainerEntityManagerFactoryBean factoryBean) {
        return new JpaTransactionManager(factoryBean.getObject());
    }

    @Bean(name = "expenseJdbcTemplate")
    public JdbcTemplate expenseJdbcTemplate(@Qualifier("expenseDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean(name = "expenseNamedJdbcTemplate")
    public NamedParameterJdbcTemplate expenseNamedJdbcTemplate(
            @Qualifier("expenseJdbcTemplate") JdbcTemplate jdbcTemplate) {
        return new NamedParameterJdbcTemplate(jdbcTemplate);
    }

    @Bean(name = "expenseSimpleJdbcCall")
    public SimpleJdbcCall expenseSimpleJdbcCall(@Qualifier("expenseJdbcTemplate") JdbcTemplate jdbcTemplate) {
        return new SimpleJdbcCall(jdbcTemplate);
    }

    private Properties jpaProperties() {
        Properties props = new Properties();
        props.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect");
        props.setProperty("hibernate.show_sql", "true");
        props.setProperty("hibernate.format_sql", "true");
        props.setProperty("hibernate.hbm2ddl.auto", "none"); // ← Prevents table creation
        return props;
    }
}

