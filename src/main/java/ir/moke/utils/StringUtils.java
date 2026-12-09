package ir.moke.utils;

import ir.moke.MokeException;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.List;
import java.util.Random;

public class StringUtils {
    private static final String validPasswordCharacter = "^[A-Za-z\\d!@#$%^&*()_+?=\\-,.{}\\[\\]]+$";
    private static final String alphabeticNumberPattern = "^[A-Za-z\\d]+$";
    private static final int SECURITY_RANDOM_LENGTH = 32;
    private static final String NUMBERS = "0123456789";
    private static final String ALPHABETIC = "abcdefghijklmnopqrstuvwxyz";
    private static final String ALPHABETIC_CAPITAL = ALPHABETIC.toUpperCase();
    private static final String ALL_CHARACTERS = ALPHABETIC + ALPHABETIC_CAPITAL + NUMBERS;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String NAME_PATTERN = "^[A-Za-z0-9_.-]+$";

    public static String formatSize(long v) {
        if (v < 1024) return v + " B";
        int z = (63 - Long.numberOfLeadingZeros(v)) / 10;
        return String.format("%.1f %sB", (double) v / (1L << (z * 10)), " KMGTPE".charAt(z));
    }

    public static String hashPassword(String password) {
        return DigestUtils.sha512Hex(password);
    }

    public static String randomHash() {
        byte[] bytes = new byte[SECURITY_RANDOM_LENGTH];
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(bytes);
        return DigestUtils.toBase64(bytes);
    }

    public static boolean isEmpty(String str) {
        return str == null || str.isEmpty();
    }

    public static boolean isNumeric(String str) {
        return !isEmpty(str) && str.chars().allMatch(Character::isDigit);
    }

    public static boolean isAlphabetic(String str) {
        return !isEmpty(str) && str.chars().allMatch(Character::isAlphabetic);
    }

    public static boolean isAlphaNumeric(String str) {
        return !isEmpty(str) && str.matches(alphabeticNumberPattern);
    }

    public static boolean isLetter(String str) {
        return !isEmpty(str) && str.chars().allMatch(Character::isLetter);
    }

    public static boolean isLetterOrDigit(String str) {
        return !isEmpty(str) && str.chars().allMatch(Character::isLetterOrDigit);
    }

    public static boolean isDefined(String str) {
        return str.chars().allMatch(Character::isDefined);
    }

    public static boolean isValidPassword(String str) {
        return !isEmpty(str) && str.matches(validPasswordCharacter);
    }

    public static boolean isBoolean(String str) {
        return !isEmpty(str) && (str.equalsIgnoreCase("true") || str.equalsIgnoreCase("false"));
    }

    public static int generateRandomNumber() {
        Random r = new Random();
        int low = 1000;
        int high = 9999;
        return r.nextInt(high - low) + low;
    }

    public static int generateRandomNumber(int low, int high) {
        Random r = new Random();
        return r.nextInt(high - low) + low;
    }

    public static String randomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = SECURE_RANDOM.nextInt(ALL_CHARACTERS.length());
            char randomChar = ALL_CHARACTERS.charAt(index);
            sb.append(randomChar);
        }
        return sb.toString();
    }

    public static String randomCaptcha(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = SECURE_RANDOM.nextInt(ALPHABETIC_CAPITAL.length());
            char randomChar = ALPHABETIC_CAPITAL.charAt(index);
            sb.append(randomChar);
        }
        return sb.toString();
    }

    public static byte[] generateRandomBytes(int length) {
        byte[] iv = new byte[length];
        SecureRandom random = new SecureRandom();
        random.nextBytes(iv);
        return iv;
    }

    public static String getWord() {
        try {
            Path wordsPath = Path.of("/etc/words");
            List<String> lines = Files.readAllLines(wordsPath);
            int count = lines.size();
            return lines.get(generateRandomNumber(1, count));
        } catch (Exception e) {
            throw new MokeException(e);
        }
    }

    public static String truncateString(String input, int firstChars, int lastChars) {
        if (input == null || input.length() <= firstChars + lastChars) {
            return input;
        }
        String firstPart = input.substring(0, firstChars);
        String lastPart = input.substring(input.length() - lastChars);

        return firstPart + "..." + lastPart;
    }

    public static boolean isValidName(String name) {
        return !isEmpty(name) && name.matches(NAME_PATTERN);
    }

    public static boolean isHttpUrl(String url) {
        if (isEmpty(url)) return false;

        try {
            URI uri = URI.create(url);
            return ("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme())) && uri.getHost() != null;
        } catch (Exception e) {
            return false;
        }
    }
}
