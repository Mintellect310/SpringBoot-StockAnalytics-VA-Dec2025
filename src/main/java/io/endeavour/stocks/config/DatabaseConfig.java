package io.endeavour.stocks.config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.Database;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import javax.sql.DataSource;

/**
 * NOTE: This class is not necessary for today.
 * It was just written to highlight how things work behind the scenes.
 */
@Configuration
@EnableJpaRepositories(basePackages = {"io.endeavour.stocks.repository.stocks"}, entityManagerFactoryRef = "entityManagerFactory", transactionManagerRef = "transactionManager")
public class DatabaseConfig {

    // Create a datasource from only these properties
    @Bean(value = "dataSource")
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSource dataSource() {
        return DataSourceBuilder.create().build();
    }

    /**
     * This method will be called at Application Startup and is used to create
     * a JDBC Template object from the datasource, that has been defined by
     * the parameters set as spring.datasource in the application.properties file
     * @return
     */
    // Scope: Singleton (implied) - you can define other scopes too.
    @Bean(value = "jdbcTemplate")
    public JdbcTemplate getJdbcTemplate() {
        return new JdbcTemplate(dataSource());
    }

    // Redundant
    @Bean(value = "namedParamJdbcTemplate")
    public NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {
        return new NamedParameterJdbcTemplate(dataSource());
    }

    /**
     * Bean definition to create EntityManagerFactory
     * 1) Create an object of LocalContainerEntityManagerFactoryBean
     * 2) Set the datasource for the EntityManagerFactory
     * 3) Set the path of the packages where it could find Entity classes
     * 4) Define a vendor who implements JPA, Hibernate in this case
     * 5) Inject the vendor Adapter into the EntityManagerFactory to be used
     */
    @Bean(value = "entityManagerFactory")
    public LocalContainerEntityManagerFactoryBean getEntityManagerFactory() {
        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setDataSource(dataSource());
        emf.setPackagesToScan("io.endeavour.stocks.entity.stocks");

        HibernateJpaVendorAdapter jpaVendorAdapter = new HibernateJpaVendorAdapter();
        jpaVendorAdapter.setShowSql(true);
        jpaVendorAdapter.setDatabase(Database.POSTGRESQL);
        emf.setJpaVendorAdapter(jpaVendorAdapter);

        return emf;
    }

    /**
     * Method that defines the bean definition to create Transaction Manager used by JPA to connect to the database
     * @param entityManagerFactory Inject the entityManagerFactory instance created from the previous bean definition
     * @return
     */
    @Bean("transactionManager")
    public JpaTransactionManager getTransactionManager(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
        JpaTransactionManager jpaTransactionManager = new JpaTransactionManager();
        jpaTransactionManager.setEntityManagerFactory(entityManagerFactory);
        return jpaTransactionManager;
    }

}
