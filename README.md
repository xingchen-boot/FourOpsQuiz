# 小学四则运算题目生成器

这是一个用于生成小学四则运算题目的程序，支持命令行和图形界面两种使用方式。

## 功能特点

1. 生成指定数量的四则运算题目
2. 支持自然数和真分数运算
3. 支持加减乘除四种运算符
4. 支持括号表达式
5. 确保计算过程不产生负数
6. 除法结果为真分数
7. 每道题目运算符个数不超过3个
8. 保证生成的题目不重复
9. 支持对题目和答案进行评分
10. 提供图形用户界面

## 技术栈

- 后端: Java
- 前端: HTML, CSS, JavaScript
- 构建工具: Maven

## 使用方法

### 命令行方式

#### 生成题目
```bash
java -jar math-calculator.jar -n <题目数量> -r <数值范围>
```
例如：
```bash
java -jar math-calculator.jar -n 10 -r 10
```

#### 评分
```bash
java -jar math-calculator.jar -e <题目文件> -a <答案文件>
```
例如：
```bash
java -jar math-calculator.jar -e Exercises.txt -a Answers.txt
```

### 图形界面方式

1. 打开 `index.html` 文件
2. 在生成题目选项卡中设置题目数量和数值范围，点击生成按钮
3. 在评分选项卡中选择题目文件和答案文件，点击评分按钮

## 构建项目

### 使用Maven构建
```bash
mvn clean package
```

构建完成后，可执行JAR文件将生成在 `target` 目录下。

### 手动编译
```bash
mkdir -p bin
javac -d bin src/main/java/com/calculator/*.java
```

运行编译后的程序：
```bash
java -cp bin com.calculator.CalculatorApp -n 10 -r 10
```

## 文件说明

- **Exercises.txt**: 生成的题目文件
- **Answers.txt**: 对应的答案文件
- **Grade.txt**: 评分结果文件

## 分数格式说明

- 真分数：如3/5表示五分之三
- 带分数：如2'3/8表示二又八分之三

## 注意事项

1. 数值范围参数必须给定，且大于等于1
2. 题目数量最多支持10000道
3. 生成的题目会自动保存到当前目录下的Exercises.txt文件中
4. 答案会自动保存到当前目录下的Answers.txt文件中
5. 评分结果会自动保存到当前目录下的Grade.txt文件中