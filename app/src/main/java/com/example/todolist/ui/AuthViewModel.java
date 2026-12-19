package com.example.todolist.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.todolist.data.AuthRepository;

/**
 * 登录/注册页面的状态：加载中与认证结果。
 */
public class AuthViewModel extends AndroidViewModel {

    private final AuthRepository repository;
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<AuthRepository.AuthResult> authResult = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        repository = AuthRepository.getInstance(application);
    }

    public LiveData<Boolean> isLoading() {
        return loading;
    }

    public LiveData<AuthRepository.AuthResult> getAuthResult() {
        return authResult;
    }

    public void login(String username, String password) {
        if (Boolean.TRUE.equals(loading.getValue())) {
            return;
        }
        loading.setValue(true);
        repository.login(username, password, result -> {
            loading.setValue(false);
            authResult.setValue(result);
        });
    }

    public void register(String username, String password) {
        if (Boolean.TRUE.equals(loading.getValue())) {
            return;
        }
        loading.setValue(true);
        repository.register(username, password, result -> {
            loading.setValue(false);
            authResult.setValue(result);
        });
    }
}
