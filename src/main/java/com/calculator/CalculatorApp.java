package com.calculator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 主应用程序类，处理命令行参数和调用其他类的功能
 */
public class CalculatorApp {

    public static void main(String[] args) {
        try {
            parseArguments(args);
        } catch (Exception e) {
            System.err.println("错误: " + e.getMessage());
            printHelp();
        }
    }

    /**
     * 解析命令行参数
     * @param args 命令行参数
     * @throws IOException IO异常
     */
    private static void parseArguments(String[] args) throws IOException {
        if (args.length < 2) {
            throw new IllegalArgumentException("参数不足");
        }

        if (args[0].equals("-n") && args.length >= 3 && args[2].equals("-r")) {
            // 生成题目模式
            int count = Integer.parseInt(args[1]);
            int range = Integer.parseInt(args[3]);
            generateExercises(count, range);
        } else if (args[0].equals("-e") && args.length >= 4 && args[2].equals("-a")) {
            // 评分模式
            String exerciseFile = args[1];
            String answerFile = args[3];
            gradeExercises(exerciseFile, answerFile);
        } else {
            throw new IllegalArgumentException("无效的参数组合");
        }
    }

    /**
     * 生成练习题
     * @param count 题目数量
     * @param range 数值范围
     * @throws IOException IO异常
     */
    private static void generateExercises(int count, int range) throws IOException {
        if (range < 1) {
            throw new IllegalArgumentException("范围参数必须大于等于1");
        }

        if (count <= 0 || count > 10000) {
            throw new IllegalArgumentException("题目数量必须在1到10000之间");
        }

        // 生成表达式
        ExpressionGenerator generator = new ExpressionGenerator(range);
        List<String> expressions = generator.generateExpressions(count);

        // 计算答案
        List<String> answers = new ArrayList<>();
        for (String expression : expressions) {
            Fraction result = ExpressionEvaluator.evaluate(expression);
            answers.add(result.toString());
        }

        // 写入文件
        FileHandler.writeExpressionsToFile(expressions, "Exercises.txt");
        FileHandler.writeAnswersToFile(answers, "Answers.txt");

        System.out.println("已成功生成" + count + "道题目和答案");
        System.out.println("题目文件: Exercises.txt");
        System.out.println("答案文件: Answers.txt");
    }

    /**
     * 评练习题
     * @param exerciseFile 题目文件
     * @param answerFile 答案文件
     * @throws IOException IO异常
     */
    private static void gradeExercises(String exerciseFile, String answerFile) throws IOException {
        // 读取题目和答案
        List<String> expressions = FileHandler.readExpressionsFromFile(exerciseFile);
        List<String> answers = FileHandler.readAnswersFromFile(answerFile);

        if (expressions.size() != answers.size()) {
            throw new IllegalArgumentException("题目数量和答案数量不匹配");
        }

        // 评分
        List<Integer> correctNumbers = new ArrayList<>();
        List<Integer> wrongNumbers = new ArrayList<>();

        for (int i = 0; i < expressions.size(); i++) {
            Fraction correctAnswer = ExpressionEvaluator.evaluate(expressions.get(i));
            Fraction userAnswer = Fraction.parseFraction(answers.get(i));

            if (correctAnswer.compareTo(userAnswer) == 0) {
                correctNumbers.add(i + 1); // 题号从1开始
            } else {
                wrongNumbers.add(i + 1);
            }
        }

        // 写入评分结果
        FileHandler.writeGradeToFile(correctNumbers.size(), correctNumbers, 
                                   wrongNumbers.size(), wrongNumbers, "Grade.txt");

        System.out.println("评分完成");
        System.out.println("正确题目数量: " + correctNumbers.size());
        System.out.println("错误题目数量: " + wrongNumbers.size());
        System.out.println("评分结果已保存到: Grade.txt");
    }

    /**
     * 打印帮助信息
     */
    private static void printHelp() {
        System.out.println("使用方法:");
        System.out.println("1. 生成题目:");
        System.out.println("   java -jar math-calculator.jar -n <题目数量> -r <数值范围>");
        System.out.println("   例如: java -jar math-calculator.jar -n 10 -r 10");
        System.out.println("2. 评分:");
        System.out.println("   java -jar math-calculator.jar -e <题目文件> -a <答案文件>");
        System.out.println("   例如: java -jar math-calculator.jar -e Exercises.txt -a Answers.txt");
    }
}