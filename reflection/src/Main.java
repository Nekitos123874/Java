import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//KT1
//Number 1
enum PaymentStatus {
    SUCCESS, PENDING, FAILED
}

record PaymentTransaction(String id, BigDecimal amount,
                          PaymentStatus status, LocalDateTime createdAt) {

    @Override
    public String toString() {
        String money = (amount == null ? "0.00" : amount.toPlainString()) + " RUB";
        String st = (status == null ? "unknown" : status.name().toLowerCase());
        return "PaymentTransaction[id=" + id +
                ", amount=" + money +
                ", status=" + st +
                ", createdAt=" + createdAt + "]";
    }
}

//Number 2
sealed interface Notification permits EmailNotification, Notification.SmsNotification, PushNotification {

    final class SmsNotification implements Notification {
        final String phone;

        SmsNotification(String phone) { this.phone = phone; }

        String phone() { return phone; }
    }
}

record EmailNotification(String email) implements Notification { }

final class PushNotification implements Notification {
    final String deviceToken;

    PushNotification(String deviceToken) { this.deviceToken = deviceToken; }

    String deviceToken() { return deviceToken; }
}

//Number 3
class DataProcessor {

    public void process() {
        Thread t = new Thread(() -> System.out.println("Processing in background..."));
        t.start();
    }
    public void anonymousStillUseful() {
        java.util.concurrent.Callable<String> withState =
                new java.util.concurrent.Callable<>() {
                    private int counter = 0;
                    @Override public String call() { return "call#" + (++counter); }
                };
        java.util.concurrent.atomic.AtomicInteger ai = new java.util.concurrent.atomic.AtomicInteger();
        ai.incrementAndGet();
        try { System.out.println(withState.call()); } catch (Exception ignored) { }
    }
}


//KT2
//Number 1

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@interface NotNull { }

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@interface Length { int max(); }

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@interface Range { int min(); int max(); }

//Number 2

final class Validator {

    private Validator() { }

    static List<String> validate(Object obj) {
        List<String> errors = new ArrayList<>();
        if (obj == null) return errors;

        Class<?> clazz = obj.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);

            Object value;
            try {
                value = field.get(obj);
            } catch (IllegalAccessException e) {
                continue;
            }

            if (field.isAnnotationPresent(NotNull.class) && value == null) {
                errors.add("Field " + field.getName() + " must not be null");
            }

            if (field.isAnnotationPresent(Length.class) && value instanceof String s) {
                int max = field.getAnnotation(Length.class).max();
                if (s.length() > max) {
                    errors.add("Field " + field.getName() + " length exceeds max value");
                }
            }

            if (field.isAnnotationPresent(Range.class) && value instanceof Number n) {
                Range r = field.getAnnotation(Range.class);
                double d = n.doubleValue();
                if (d < r.min() || d > r.max()) {
                    errors.add("Field " + field.getName() +
                            " must be in range [" + r.min() + "; " + r.max() + "]");
                }
            }
        }
        return errors;
    }
}

class UserDto {
    @NotNull
    private String name;

    @Length(max = 10)
    private String login;

    @Range(min = 0, max = 150)
    private Integer age;

    @Length(max = 5)
    private Integer wrongTarget;

    UserDto(String name, String login, Integer age, Integer wrongTarget) {
        this.name = name;
        this.login = login;
        this.age = age;
        this.wrongTarget = wrongTarget;
    }
}

public class Main {

    static String getRoutingKey(Notification notification) {
        return switch (notification) {
            case EmailNotification e -> "email.route." + e.email();
            case Notification.SmsNotification s -> "sms.route." + s.phone();
            case PushNotification p -> "push.route." + p.deviceToken();
        };
    }

    public static void main(String[] args) {

        System.out.println("KT 1. Number 1");
        PaymentTransaction tx = new PaymentTransaction(
                "TXN-1", new BigDecimal("100.50"),
                PaymentStatus.SUCCESS, LocalDateTime.now());
        System.out.println(tx);

        System.out.println("Number 2");
        List<Notification> list = List.of(
                new EmailNotification("user@mail.com"),
                new Notification.SmsNotification("+7-900-000-00-00"),
                new PushNotification("device-token-xyz"));
        for (Notification n : list) {
            System.out.println(n.getClass().getSimpleName() + " -> " + getRoutingKey(n));
        }

        System.out.println("Number 3");
        new DataProcessor().process();
        new DataProcessor().anonymousStillUseful();

        System.out.println("KT 2. Number 2");
        UserDto bad = new UserDto(null, "very-long-login-123", 200, 999);
        System.out.println("Ошибки:");
        Validator.validate(bad).forEach(e -> System.out.println("  - " + e));

        UserDto good = new UserDto("Ivan", "ivan", 30, 1);
        System.out.println("Ошибки для good: " + Validator.validate(good));
    }
}