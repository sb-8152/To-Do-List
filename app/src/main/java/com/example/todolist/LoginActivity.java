package com.example.todolist;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.todolist.data.AuthRepository;
import com.example.todolist.data.SessionManager;
import com.example.todolist.databinding.ActivityLoginBinding;
import com.example.todolist.ui.AuthViewModel;
import com.example.todolist.util.AuthValidator;
import com.example.todolist.util.WindowInsetsHelper;

/**
 * 登录页，也是应用的唯一启动入口。
 * 已登录时直接进入主界面；未登录时展示登录表单并支持跳转注册。
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthViewModel viewModel;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        sessionManager = SessionManager.getInstance(this);
        if (sessionManager.isLoggedIn()) {
            openMain();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.applySystemBarsAndImePadding(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.btnRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
        binding.editPassword.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });

        viewModel.isLoading().observe(this, loading -> {
            boolean isLoading = Boolean.TRUE.equals(loading);
            binding.btnLogin.setEnabled(!isLoading);
            binding.btnRegister.setEnabled(!isLoading);
            binding.btnLogin.setText(isLoading ? R.string.logging_in : R.string.login);
        });

        viewModel.getAuthResult().observe(this, result -> {
            if (result == null) {
                return;
            }
            if (result.getStatus() == AuthRepository.Status.SUCCESS) {
                sessionManager.saveSession(result.getUserId(), result.getUsername());
                openMain();
            } else if (result.getStatus() == AuthRepository.Status.INVALID_CREDENTIALS) {
                binding.inputPassword.setError(getString(R.string.error_invalid_credentials));
            } else {
                Toast.makeText(this, R.string.error_auth_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void attemptLogin() {
        if (Boolean.TRUE.equals(viewModel.isLoading().getValue())) {
            return;
        }
        binding.inputUsername.setError(null);
        binding.inputPassword.setError(null);

        CharSequence rawUsername = binding.editUsername.getText();
        CharSequence rawPassword = binding.editPassword.getText();
        String usernameText = rawUsername == null ? null : rawUsername.toString();
        String password = rawPassword == null ? "" : rawPassword.toString();

        String username = AuthValidator.normalizeUsername(usernameText);
        if (username == null) {
            binding.inputUsername.setError(
                    AuthValidator.isBlank(usernameText)
                            ? getString(R.string.error_username_empty)
                            : getString(R.string.error_username_invalid));
            binding.editUsername.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            binding.inputPassword.setError(getString(R.string.error_password_empty));
            binding.editPassword.requestFocus();
            return;
        }
        if (!AuthValidator.isValidPassword(password)) {
            binding.inputPassword.setError(getString(R.string.error_password_invalid));
            binding.editPassword.requestFocus();
            return;
        }
        viewModel.login(username, password);
    }

    private void openMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
