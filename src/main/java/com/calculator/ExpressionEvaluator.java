package com.calculator;

import java.util.Stack;

/**
 * 表达式计算类，用于计算四则运算表达式的结果
 */
public class ExpressionEvaluator {
    /**
     * 计算表达式的结果
     * @param expression 表达式字符串
     * @return 计算结果
     */
    public static Fraction evaluate(String expression) {
        // 移除等号
        expression = expression.replace("=", "").trim();
        
        // 处理表达式计算
        return evaluateExpression(expression);
    }

    /**
     * 计算表达式
     * @param expression 表达式字符串
     * @return 计算结果
     */
    private static Fraction evaluateExpression(String expression) {
        // 使用两个栈：一个存储数字，一个存储运算符
        Stack<Fraction> numbers = new Stack<>();
        Stack<Character> operators = new Stack<>();

        int i = 0;
        while (i < expression.length()) {
            char c = expression.charAt(i);
            
            // 跳过空格
            if (c == ' ') {
                i++;
                continue;
            }
            
            // 处理括号
            if (c == '(') {
                operators.push(c);
                i++;
            } else if (c == ')') {
                // 计算括号内的表达式
                while (!operators.isEmpty() && operators.peek() != '(') {
                    numbers.push(applyOperator(operators.pop(), numbers.pop(), numbers.pop()));
                }
                operators.pop(); // 弹出左括号
                i++;
            } 
            // 处理运算符
            else if (isOperator(c)) {
                // 处理优先级
                while (!operators.isEmpty() && precedence(operators.peek()) >= precedence(c)) {
                    numbers.push(applyOperator(operators.pop(), numbers.pop(), numbers.pop()));
                }
                operators.push(c);
                i++;
            } 
            // 处理数字
            else {
                StringBuilder sb = new StringBuilder();
                // 收集数字字符（包括分数形式的'/'和带分数的'）
                while (i < expression.length() && (Character.isDigit(expression.charAt(i)) || 
                       expression.charAt(i) == '/' || expression.charAt(i) == '\'')) {
                    sb.append(expression.charAt(i));
                    i++;
                }
                numbers.push(Fraction.parseFraction(sb.toString()));
            }
        }
        
        // 处理剩余的运算符
        while (!operators.isEmpty()) {
            numbers.push(applyOperator(operators.pop(), numbers.pop(), numbers.pop()));
        }
        
        // 栈顶元素就是最终结果
        return numbers.pop();
    }

    /**
     * 判断字符是否为运算符
     * @param c 字符
     * @return 如果是运算符返回true
     */
    private static boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '×' || c == '÷';
    }

    /**
     * 获取运算符的优先级
     * @param operator 运算符
     * @return 优先级
     */
    private static int precedence(char operator) {
        if (operator == '+' || operator == '-') {
            return 1;
        } else if (operator == '×' || operator == '÷') {
            return 2;
        }
        return 0;
    }

    /**
     * 应用运算符到两个操作数
     * @param operator 运算符
     * @param b 第二个操作数
     * @param a 第一个操作数
     * @return 计算结果
     */
    private static Fraction applyOperator(char operator, Fraction b, Fraction a) {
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
}