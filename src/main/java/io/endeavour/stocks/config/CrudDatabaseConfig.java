package io.endeavour.stocks.config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.Database;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import javax.sql.DataSource;

@Configuration
@EnableJpaRepositories(
        basePackages = {"io.endeavour.stocks.repository.crud"},
        entityManagerFactoryRef = "entityManagerFactoryCrud",
        transactionManagerRef = "transactionManagerCrud"
)
public class CrudDatabaseConfig {

    @Bean(name = "dataSourceCrud")
    @ConfigurationProperties(prefix = "spring.datasource-crudjpa")
    public DataSource dataSourceCrud() {
        return DataSourceBuilder.create().build();
    }

    @Bean("entityManagerFactoryCrud")
    public LocalContainerEntityManagerFactoryBean getEntityManagerFactoryCrud() {
        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setDataSource(dataSourceCrud());
        emf.setPackagesToScan("io.endeavour.stocks.entity.crud");

        HibernateJpaVendorAdapter jpaVendorAdapter = new HibernateJpaVendorAdapter();
        jpaVendorAdapter.setShowSql(true);
        jpaVendorAdapter.setDatabase(Database.POSTGRESQL);
        emf.setJpaVendorAdapter(jpaVendorAdapter);
        return emf;
    }

    @Bean(name = "transactionManagerCrud")
    public JpaTransactionManager getTransactionManagerCrud(@Qualifier("entityManagerFactoryCrud") EntityManagerFactory entityManagerFactory) {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory);
        return transactionManager;
    }
}
