package com.rugid.account.validation;

public class Patterns {
    public static final String USERNAME = "^(\\s*(?!.*--)[-—\\s]?\\s*\\p{L}+\\s*[-—\\s]?\\s*)+$";

    public static final String EMAIL = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^-]+(?:\\.[a-zA-Z0-9_!#$%&'*+/=?`{|}~^-]+)*@"
            + "[a-zA-Z0-9-]+(?:\\.[a-zA-Z0-9-]+)*$";
}
