package com.csvtomysql.csvtomysql.config;

import org.springframework.batch.item.ItemProcessor;

import com.csvtomysql.csvtomysql.model.User;

public class UserItemProcessor implements ItemProcessor <User,User>{

    @Override
    public User process(User item) throws Exception {
        
        return item;
    }
    
    
}
