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
import com.example.todolist.databinding.ActivityRegisterBinding;
import com.example.todolist.ui.AuthViewModel;
import com.example.todolist.util.AuthValidator;
import com.example.todolist.util.WindowInsetsHelper;

/**
 * 注册页：校验用户名、密码与确认密码，注册成功后自动登录。
 */
public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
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

        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.applySystemBarsAndImePadding(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.btnRegister.setOnClickListener(v -> attemptRegister());
        binding.btnBackToLogin.setOnClickListener(v -> finish());
        binding.editConfirmPassword.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptRegister();
                return true;
            }
            return false;
        });

        viewModel.isLoading().observe(this, loading -> {
            boolean isLoading = Boolean.TRUE.equals(loading);
            binding.btnRegister.setEnabled(!isLoading);
            binding.btnBackToLogin.setEnabled(!isLoading);
            binding.btnRegister.setText(isLoading
                    ? R.string.registering : R.string.register_and_login);
        });

        viewModel.getAuthResult().observe(this, result -> {
            if (result == null) {
                return;
            }
            if (result.getStatus() == AuthRepository.Status.SUCCESS) {
                sessionManager.saveSession(result.getUserId(), result.getUsername());
                openMain();
            } else if (result.getStatus() == AuthRepository.Status.USERNAME_TAKEN) {
                binding.inputUsername.setError(getString(R.string.error_username_taken));
                binding.editUsername.requestFocus();
            } else {
                Toast.makeText(this, R.string.error_auth_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void attemptRegister() {
        if (Boolean.TRUE.equals(viewModel.isLoading().getValue())) {
            return;
        }
        binding.inputUsername.setError(null);
        binding.inputPassword.setError(null);
        binding.inputConfirmPassword.setError(null);

        CharSequence rawUsername = binding.editUsername.getText();
        CharSequence rawPassword = binding.editPassword.getText();
        CharSequence rawConfirm = binding.editConfirmPassword.getText();
        String usernameText = rawUsername == null ? null : rawUsername.toString();
        String password = rawPassword == null ? "" : rawPassword.toString();
        String confirm = rawConfirm == null ? "" : rawConfirm.toString();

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
        if (confirm.isEmpty()) {
            binding.inputConfirmPassword.setError(
                    getString(R.string.error_confirm_password_empty));
            binding.editConfirmPassword.requestFocus();
            return;
        }
        if (!AuthValidator.passwordsMatch(password, confirm)) {
            binding.inputConfirmPassword.setError(
                    getString(R.string.error_password_mismatch));
            binding.editConfirmPassword.requestFocus();
            return;
        }
        viewModel.register(username, password);
    }

    private void openMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
