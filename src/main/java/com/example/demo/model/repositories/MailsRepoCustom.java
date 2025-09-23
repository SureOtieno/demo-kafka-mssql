package com.example.demo.model.repositories;

import java.util.Map;

public interface MailsRepoCustom {
    Object[] getAllMails(Map<String, String> params) throws NumberFormatException;
}
