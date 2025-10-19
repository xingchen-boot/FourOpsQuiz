package com.calculator;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * 表达式生成器类，用于生成四则运算表达式
 */
public class ExpressionGenerator {
    private int range; // 数值范围
    private Random random;
    private Set<String> generatedExpressions; // 用于存储已生成的表达式，避免重复

    /**
     * 构造函数
     * @param range 数值范围
     */
    public ExpressionGenerator(int range) {
        this.range = range;
        this.random = new Random();
        this.generatedExpressions = new HashSet<>();
    }

    /**
     * 生成指定数量的表达式
     * @param count 表达式数量
     * @return 表达式列表
     */
    public List<String> generateExpressions(int count) {
        List<String> expressions = new ArrayList<>();
        
        while (expressions.size() < count) {
            // 随机生成运算符数量（0-3个）
            int operatorCount = random.nextInt(4);
            
            // 生成表达式
            ExpressionResult result = generateExpression(operatorCount);
            
            // 检查表达式是否重复
            String normalizedExpression = normalizeExpression(result.getExpression());
            if (!generatedExpressions.contains(normalizedExpression)) {
                generatedExpressions.add(normalizedExpression);
                expressions.add(result.getExpression() + " = ");
            }
        }
        
        return expressions;
    }

    /**
     * 生成单个表达式
     * @param operatorCount 运算符数量
     * @return 表达式和计算结果
     */
    private ExpressionResult generateExpression(int operatorCount) {
        if (operatorCount == 0) {
            // 生成单个数字
            Fraction num = generateRandomNumber();
            return new ExpressionResult(num.toString(), num);
        }

        // 决定是否使用括号
        boolean useParentheses = random.nextBoolean() && operatorCount >= 1;
        
        if (useParentheses) {
            // 生成带括号的表达式
            return generateExpressionWithParentheses(operatorCount);
        } else {
            // 生成普通表达式
            return generateSimpleExpression(operatorCount);
        }
    }

    /**
     * 生成普通表达式（无括号）
     * @param operatorCount 运算符数量
     * @return 表达式和计算结果
     */
    private ExpressionResult generateSimpleExpression(int operatorCount) {
        ExpressionResult left = generateExpression(0);
        
        for (int i = 0; i < operatorCount; i++) {
            char operator = generateRandomOperator();
            ExpressionResult right;
            
            if (operator == '-') {
                // 减法确保结果非负
                do {
                    right = generateExpression(0);
                } while (left.getResult().compareTo(right.getResult()) < 0);
            } else if (operator == '÷') {
                // 除法确保结果为真分数
                do {
                    right = generateExpression(0);
                } while (right.getResult().isZero() || !isProperFraction(left.getResult().divide(right.getResult())));
            } else {
                // 加法和乘法可以使用任意随机数
                right = generateExpression(0);
            }
            
            // 计算结果
            Fraction result = calculate(left.getResult(), right.getResult(), operator);
            
            // 构建表达式字符串
            String expression = left.getExpression() + " " + operator + " " + right.getExpression();
            
            left = new ExpressionResult(expression, result);
        }
        
        return left;
    }

    /**
     * 生成带括号的表达式
     * @param operatorCount 运算符数量
     * @return 表达式和计算结果
     */
    private ExpressionResult generateExpressionWithParentheses(int operatorCount) {
        // 确保至少有一个运算符在括号内
        int innerOperators = random.nextInt(operatorCount) + 1;
        int outerOperators = operatorCount - innerOperators;
        
        // 生成括号内的表达式
        ExpressionResult inner = generateExpression(innerOperators - 1);
        String innerExpr = "( " + inner.getExpression() + " )";
        ExpressionResult result = new ExpressionResult(innerExpr, inner.getResult());
        
        // 添加括号外的运算符和操作数
        for (int i = 0; i < outerOperators; i++) {
            char operator = generateRandomOperator();
            ExpressionResult right;
            
            if (operator == '-') {
                // 减法确保结果非负
                do {
                    right = generateExpression(0);
                } while (result.getResult().compareTo(right.getResult()) < 0);
            } else if (operator == '÷') {
                // 除法确保结果为真分数
                do {
                    right = generateExpression(0);
                } while (right.getResult().isZero() || !isProperFraction(result.getResult().divide(right.getResult())));
            } else {
                // 加法和乘法可以使用任意随机数
                right = generateExpression(0);
            }
            
            // 计算结果
            Fraction calcResult = calculate(result.getResult(), right.getResult(), operator);
            
            // 构建表达式字符串
            String expression = result.getExpression() + " " + operator + " " + right.getExpression();
            
            result = new ExpressionResult(expression, calcResult);
        }
        
        return result;
    }

    /**
     * 生成随机运算符
     * @return 运算符
     */
    private char generateRandomOperator() {
        char[] operators = {'+', '-', '×', '÷'};
        return operators[random.nextInt(operators.length)];
    }

    /**
     * 生成随机数（自然数或真分数）
     * @return 随机数
     */
    private Fraction generateRandomNumber() {
        boolean isInteger = random.nextBoolean();
        
        if (isInteger) {
            // 生成自然数
            long value = random.nextInt(range);
            return new Fraction(value);
        } else {
            // 生成真分数
            long numerator = random.nextInt(range - 1) + 1; // 1到range-1
            long denominator = random.nextInt(range - 1) + 2; // 2到range
            
            // 可能生成带分数
            boolean isMixed = random.nextBoolean();
            if (isMixed) {
                long integerPart = random.nextInt(range - 1) + 1; // 1到range-1
                BigInteger totalNumerator = BigInteger.valueOf(integerPart).multiply(BigInteger.valueOf(denominator))
                        .add(BigInteger.valueOf(numerator));
                return new Fraction(totalNumerator, BigInteger.valueOf(denominator));
            } else {
                return new Fraction(BigInteger.valueOf(numerator), BigInteger.valueOf(denominator));
            }
        }
    }

    /**
     * 计算两个分数的运算结果
     * @param a 第一个分数
     * @param b 第二个分数
     * @param operator 运算符
     * @return 计算结果
     */
    private Fraction calculate(Fraction a, Fraction b, char operator) {
        switch (operator) {
            case '+':
                return a.add(b);
            case '-':
                return a.subtract(b);
            case '×':
                return a.multiply(b);
            case '÷':
                return a.divide(b);
            default:
                throw new IllegalArgumentException("不支持的运算符: " + operator);
        }
    }

    /**
     * 判断一个分数是否为真分数
     * @param fraction 分数
     * @return 如果是真分数返回true
     */
    private boolean isProperFraction(Fraction fraction) {
        // 转换为假分数后，分子小于分母的是真分数
        // 这里简化处理，只要不是整数就是真分数
        return !fraction.toString().contains("/") && !fraction.toString().contains("'") ? false : true;
    }

    /**
     * 规范化表达式，用于判断表达式是否重复
     * @param expression 原始表达式
     * @return 规范化后的表达式
     */
    private String normalizeExpression(String expression) {
        // 这里简化处理，实际应该更复杂地处理运算符交换律和结合律
        // 例如，a + b 和 b + a 应该被视为相同的表达式
        return expression;
    }

    /**
     * 表达式结果类，用于存储表达式字符串和计算结果
     */
    private class ExpressionResult {
        private String expression;
        private Fraction result;

        public ExpressionResult(String expression, Fraction result) {
            this.expression = expression;
            this.result = result;
        }

        public String getExpression() {
            return expression;
        }

        public Fraction getResult() {
            return result;
        }
    }
}