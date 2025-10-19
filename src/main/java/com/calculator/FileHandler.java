package com.calculator;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件处理类，用于读写文件和保存题目及答案
 */
public class FileHandler {
    /**
     * 将题目写入文件
     * @param expressions 表达式列表
     * @param filename 文件名
     * @throws IOException IO异常
     */
    public static void writeExpressionsToFile(List<String> expressions, String filename) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filename), "UTF-8"))) {
            for (int i = 0; i < expressions.size(); i++) {
                writer.write((i + 1) + ". " + expressions.get(i));
                writer.newLine();
            }
        }
    }

    /**
     * 将答案写入文件
     * @param answers 答案列表
     * @param filename 文件名
     * @throws IOException IO异常
     */
    public static void writeAnswersToFile(List<String> answers, String filename) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filename), "UTF-8"))) {
            for (int i = 0; i < answers.size(); i++) {
                writer.write((i + 1) + ". " + answers.get(i));
                writer.newLine();
            }
        }
    }

    /**
     * 从文件读取题目
     * @param filename 文件名
     * @return 题目列表
     * @throws IOException IO异常
     */
    public static List<String> readExpressionsFromFile(String filename) throws IOException {
        List<String> expressions = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(filename), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                expressions.add(line.trim());
            }
        }
        return expressions;
    }

    /**
     * 从文件读取答案
     * @param filename 文件名
     * @return 答案列表
     * @throws IOException IO异常
     */
    public static List<String> readAnswersFromFile(String filename) throws IOException {
        List<String> answers = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(filename), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                answers.add(line.trim());
            }
        }
        return answers;
    }

    /**
     * 写入评分结果到文件
     * @param correctCount 正确题数
     * @param correctNumbers 正确题号列表
     * @param wrongCount 错误题数
     * @param wrongNumbers 错误题号列表
     * @param filename 文件名
     * @throws IOException IO异常
     */
    public static void writeGradeToFile(int correctCount, List<Integer> correctNumbers, 
                                       int wrongCount, List<Integer> wrongNumbers, String filename) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filename), "UTF-8"))) {
            // 写入正确题目信息
            writer.write("Correct: " + correctCount + " (" + formatNumbers(correctNumbers) + ")");
            writer.newLine();
            
            // 写入错误题目信息
            writer.write("Wrong: " + wrongCount + " (" + formatNumbers(wrongNumbers) + ")");
            writer.newLine();
        }
    }

    /**
     * 格式化数字列表为字符串
     * @param numbers 数字列表
     * @return 格式化后的字符串
     */
    private static String formatNumbers(List<Integer> numbers) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < numbers.size(); i++) {
            sb.append(numbers.get(i));
            if (i < numbers.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }
}