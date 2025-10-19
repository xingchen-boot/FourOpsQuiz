package com.calculator;

import java.math.BigInteger;

/**
 * 分数类，用于处理真分数的表示和运算
 */
public class Fraction {
    private BigInteger numerator;   // 分子
    private BigInteger denominator; // 分母
    private BigInteger integerPart; // 整数部分

    /**
     * 构造函数，初始化分数
     * @param numerator 分子
     * @param denominator 分母
     */
    public Fraction(BigInteger numerator, BigInteger denominator) {
        if (denominator.equals(BigInteger.ZERO)) {
            throw new IllegalArgumentException("分母不能为零");
        }

        // 处理符号
        int sign = denominator.signum();
        this.numerator = numerator.multiply(BigInteger.valueOf(sign));
        this.denominator = denominator.abs();
        this.integerPart = BigInteger.ZERO;

        // 转换为带分数形式
        simplify();
    }

    /**
     * 构造函数，从整数创建分数
     * @param value 整数值
     */
    public Fraction(long value) {
        this(BigInteger.valueOf(value), BigInteger.ONE);
    }

    /**
     * 简化分数，转换为带分数形式
     */
    private void simplify() {
        // 计算整数部分
        if (numerator.abs().compareTo(denominator) >= 0) {
            integerPart = numerator.divide(denominator);
            numerator = numerator.remainder(denominator);
        }

        // 约分分数部分
        if (!numerator.equals(BigInteger.ZERO)) {
            BigInteger gcd = numerator.gcd(denominator);
            numerator = numerator.divide(gcd);
            denominator = denominator.divide(gcd);
        }
    }

    /**
     * 计算两个BigInteger的最小公倍数
     */
    private BigInteger lcm(BigInteger a, BigInteger b) {
        if (a.equals(BigInteger.ZERO) || b.equals(BigInteger.ZERO)) {
            return BigInteger.ZERO;
        }
        return a.abs().multiply(b.abs()).divide(a.gcd(b));
    }

    /**
     * 加法运算
     * @param other 另一个分数
     * @return 运算结果
     */
    public Fraction add(Fraction other) {
        // 转换为假分数进行计算
        BigInteger thisNum = integerPart.multiply(denominator).add(numerator);
        BigInteger otherNum = other.integerPart.multiply(other.denominator).add(other.numerator);

        BigInteger commonDenominator = lcm(denominator, other.denominator);
        BigInteger newNumerator = thisNum.multiply(commonDenominator.divide(denominator))
                .add(otherNum.multiply(commonDenominator.divide(other.denominator)));

        return new Fraction(newNumerator, commonDenominator);
    }

    /**
     * 减法运算
     * @param other 另一个分数
     * @return 运算结果
     */
    public Fraction subtract(Fraction other) {
        // 转换为假分数进行计算
        BigInteger thisNum = integerPart.multiply(denominator).add(numerator);
        BigInteger otherNum = other.integerPart.multiply(other.denominator).add(other.numerator);

        BigInteger commonDenominator = lcm(denominator, other.denominator);
        BigInteger newNumerator = thisNum.multiply(commonDenominator.divide(denominator))
                .subtract(otherNum.multiply(commonDenominator.divide(other.denominator)));

        return new Fraction(newNumerator, commonDenominator);
    }

    /**
     * 乘法运算
     * @param other 另一个分数
     * @return 运算结果
     */
    public Fraction multiply(Fraction other) {
        // 转换为假分数进行计算
        BigInteger thisNum = integerPart.multiply(denominator).add(numerator);
        BigInteger otherNum = other.integerPart.multiply(other.denominator).add(other.numerator);

        BigInteger newNumerator = thisNum.multiply(otherNum);
        BigInteger newDenominator = denominator.multiply(other.denominator);

        return new Fraction(newNumerator, newDenominator);
    }

    /**
     * 除法运算
     * @param other 另一个分数
     * @return 运算结果
     */
    public Fraction divide(Fraction other) {
        // 转换为假分数进行计算
        BigInteger thisNum = integerPart.multiply(denominator).add(numerator);
        BigInteger otherNum = other.integerPart.multiply(other.denominator).add(other.numerator);

        if (otherNum.equals(BigInteger.ZERO)) {
            throw new ArithmeticException("除数不能为零");
        }

        // 除以一个数等于乘以它的倒数
        BigInteger newNumerator = thisNum.multiply(other.denominator);
        BigInteger newDenominator = denominator.multiply(otherNum);

        return new Fraction(newNumerator, newDenominator);
    }

    /**
     * 比较两个分数的大小
     * @param other 另一个分数
     * @return 如果当前分数大于other返回1，等于返回0，小于返回-1
     */
    public int compareTo(Fraction other) {
        // 转换为假分数进行比较
        BigInteger thisNum = integerPart.multiply(denominator).add(numerator);
        BigInteger otherNum = other.integerPart.multiply(other.denominator).add(other.numerator);

        BigInteger left = thisNum.multiply(other.denominator);
        BigInteger right = otherNum.multiply(denominator);

        return left.compareTo(right);
    }

    /**
     * 判断是否为零
     * @return 如果分数值为零返回true
     */
    public boolean isZero() {
        return integerPart.equals(BigInteger.ZERO) && numerator.equals(BigInteger.ZERO);
    }

    /**
     * 将分数转换为字符串表示
     * @return 分数的字符串表示
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        // 处理整数部分
        if (!integerPart.equals(BigInteger.ZERO)) {
            sb.append(integerPart);
        }

        // 处理分数部分
        if (!numerator.equals(BigInteger.ZERO)) {
            if (!integerPart.equals(BigInteger.ZERO)) {
                sb.append("'");
            }
            sb.append(numerator).append("/").append(denominator);
        }

        // 如果整数部分和分数部分都为零，返回"0"
        if (sb.length() == 0) {
            return "0";
        }

        return sb.toString();
    }

    /**
     * 从字符串解析分数
     * @param str 分数字符串
     * @return 解析后的分数对象
     */
    public static Fraction parseFraction(String str) {
        str = str.trim();
        
        // 处理带分数
        if (str.contains("'")) {
            String[] parts = str.split("'");
            long integerPart = Long.parseLong(parts[0]);
            String fractionPart = parts[1];
            
            String[] fractionParts = fractionPart.split("/");
            long numerator = Long.parseLong(fractionParts[0]);
            long denominator = Long.parseLong(fractionParts[1]);
            
            // 转换为假分数
            BigInteger totalNumerator = BigInteger.valueOf(integerPart).multiply(BigInteger.valueOf(denominator))
                    .add(BigInteger.valueOf(numerator));
            return new Fraction(totalNumerator, BigInteger.valueOf(denominator));
        }
        
        // 处理普通分数
        if (str.contains("/")) {
            String[] parts = str.split("/");
            long numerator = Long.parseLong(parts[0]);
            long denominator = Long.parseLong(parts[1]);
            return new Fraction(BigInteger.valueOf(numerator), BigInteger.valueOf(denominator));
        }
        
        // 处理整数
        return new Fraction(Long.parseLong(str));
    }
}