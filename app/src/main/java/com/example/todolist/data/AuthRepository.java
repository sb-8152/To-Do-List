package com.example.todolist.data;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.todolist.util.AuthValidator;
import com.example.todolist.util.PasswordHasher;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 注册、登录与旧待办认领。所有数据库操作与密码哈希都在后台线程执行，
 * 结果统一切回主线程回调。
 */
public class AuthRepository {

    private static final String TAG = "AuthRepository";

    private static volatile AuthRepository instance;

    private final AppDatabase database;
    private final UserDao userDao;
    private final TodoDao todoDao;
    private final CategoryDao categoryDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private AuthRepository(AppDatabase database) {
        this.database = database;
        this.userDao = database.userDao();
        this.todoDao = database.todoDao();
        this.categoryDao = database.categoryDao();
    }

    public static AuthRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (AuthRepository.class) {
                if (instance == null) {
                    instance = new AuthRepository(AppDatabase.getInstance(context));
                }
            }
        }
        return instance;
    }

    public enum Status {
        SUCCESS,
        USERNAME_TAKEN,
        INVALID_CREDENTIALS,
        ERROR
    }

    public static final class AuthResult {
        private final Status status;
        private final long userId;
        private final String username;

        private AuthResult(Status status, long userId, String username) {
            this.status = status;
            this.userId = userId;
            this.username = username;
        }

        public static AuthResult success(long userId, String username) {
            return new AuthResult(Status.SUCCESS, userId, username);
        }

        public static AuthResult failure(Status status) {
            return new AuthResult(status, -1L, "");
        }

        public Status getStatus() {
            return status;
        }

        public long getUserId() {
            return userId;
        }

        public String getUsername() {
            return username;
        }
    }

    public interface AuthCallback {
        void onResult(AuthResult result);
    }

    public void login(String username, String password, AuthCallback callback) {
        executor.execute(() -> {
            AuthResult result;
            try {
                String normalized = AuthValidator.normalizeUsername(username);
                if (normalized == null || !AuthValidator.isValidPassword(password)) {
                    result = AuthResult.failure(Status.INVALID_CREDENTIALS);
                } else {
                    User user = userDao.findByUsername(normalized);
                    if (user == null || !PasswordHasher.verify(
                            password, user.getSalt(), user.getPasswordHash())) {
                        result = AuthResult.failure(Status.INVALID_CREDENTIALS);
                    } else {
                        result = AuthResult.success(user.getId(), user.getUsername());
                    }
                }
            } catch (RuntimeException e) {
                Log.e(TAG, "登录失败", e);
                result = AuthResult.failure(Status.ERROR);
            }
            postResult(callback, result);
        });
    }

    public void register(String username, String password, AuthCallback callback) {
        executor.execute(() -> {
            AuthResult result;
            try {
                String normalized = AuthValidator.normalizeUsername(username);
                if (normalized == null || !AuthValidator.isValidPassword(password)) {
                    result = AuthResult.failure(Status.ERROR);
                } else if (userDao.findByUsername(normalized) != null) {
                    result = AuthResult.failure(Status.USERNAME_TAKEN);
                } else {
                    String salt = PasswordHasher.generateSalt();
                    String hash = PasswordHasher.hash(password, salt);
                    User newUser = new User(normalized, hash, salt);
                    long userId = database.runInTransaction(() -> {
                        long id = userDao.insert(newUser);
                        long fallbackId = -1;
                        for (CategoryDefaults.Template template : CategoryDefaults.all()) {
                            long categoryId = categoryDao.insert(new Category(
                                    id, template.name, template.icon, template.color,
                                    template.sortOrder, template.fallback));
                            if (template.fallback) {
                                fallbackId = categoryId;
                            }
                        }
                        if (fallbackId <= 0) {
                            throw new IllegalStateException("Fallback category missing");
                        }
                        todoDao.claimOrphanTodosForUser(id, fallbackId);
                        return id;
                    });
                    result = AuthResult.success(userId, normalized);
                }
            } catch (SQLiteConstraintException e) {
                result = AuthResult.failure(Status.USERNAME_TAKEN);
            } catch (RuntimeException e) {
                Log.e(TAG, "注册失败", e);
                result = AuthResult.failure(Status.ERROR);
            }
            postResult(callback, result);
        });
    }

    private void postResult(AuthCallback callback, AuthResult result) {
        mainHandler.post(() -> callback.onResult(result));
    }
}
