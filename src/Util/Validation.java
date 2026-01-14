package Util;

import exception.ValidateException;

import javax.security.auth.login.AccountNotFoundException;

@FunctionalInterface
public interface Validation<T> {
    void validate(T value)throws ValidateException;
}
