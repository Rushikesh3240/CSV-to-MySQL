package com.csvtomysql.csvtomysql.config;

import javax.sql.DataSource;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;

import com.csvtomysql.csvtomysql.model.User;

@Configuration
@EnableBatchProcessing
public class BatchConfig {
    
    
    private final DataSource dataSource;

    

    public BatchConfig(DataSource dataSource){
        this.dataSource=dataSource;
    }

    // Reader
    @Bean
    public FlatFileItemReader <User> reader(){
        FlatFileItemReader<User> reader=new FlatFileItemReader<>();
        reader.setResource(new ClassPathResource("customers-100.csv"));
        reader.setLineMapper(getLineMapper());
        reader.setLinesToSkip(1);
        return reader;

    }
    private LineMapper<User>getLineMapper(){
           DefaultLineMapper<User>lineMapper=new DefaultLineMapper<>();

           DelimitedLineTokenizer lineTokenizer=new DelimitedLineTokenizer();
           lineTokenizer.setNames(new String[]{"id","firstName" ,"lastName","website"});
           lineTokenizer.setIncludedFields(new int[]{0,1,2,3});

           BeanWrapperFieldSetMapper<User> fieldSetter=new BeanWrapperFieldSetMapper<User>();
            fieldSetter.setTargetType(User.class);
           lineMapper.setLineTokenizer(lineTokenizer);
           lineMapper.setFieldSetMapper(fieldSetter);
           return lineMapper;

    }

    // simple Processor
    @Bean
    public ItemProcessor<User,User> processor(){
        return user->{
            user.setFirstName(user.getFirstName().toUpperCase());
            return user;
        };
    }

    //writer 
    @Bean
    public JdbcBatchItemWriter<User>writer(){
        JdbcBatchItemWriter<User> writer=new JdbcBatchItemWriter<>();
        writer.setItemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<User>());
    writer.setSql("INSERT INTO `new_table` (id, firstName, lastName, website) VALUES (:id, :firstName, :lastName, :website)");
        writer.setDataSource(this.dataSource);
        return writer;
    }

    @Bean
    public Job importUserJob(JobRepository jobRepository,Step importUserStep){
        return new JobBuilder("importUserJob", jobRepository)
                .start(importUserStep)
                .build();
        
    }

    @Bean
    public Step importUserStep(JobRepository jobRepository, PlatformTransactionManager transactionManager){
        return new StepBuilder("importUserStep", jobRepository)
                .<User,User>chunk(10, transactionManager)
                .reader(reader())
                .processor(processor())
                .writer(writer())
                .build();
    }



}
