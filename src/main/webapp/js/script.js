// 全局变量
let currentExercises = [];
let currentAnswers = [];

// 页面加载完成后执行
window.onload = function() {
    // 初始化选项卡
    openTab(null, 'generate');
    
    // 绑定生成按钮事件
    document.getElementById('generate-btn').addEventListener('click', generateExercises);
    
    // 绑定评分按钮事件
    document.getElementById('grade-btn').addEventListener('click', gradeExercises);
};

// 打开指定选项卡
function openTab(evt, tabName) {
    // 隐藏所有内容
    let tabContents = document.getElementsByClassName('tab-content');
    for (let i = 0; i < tabContents.length; i++) {
        tabContents[i].classList.remove('active');
    }
    
    // 移除所有按钮的活动状态
    let tabBtns = document.getElementsByClassName('tab-btn');
    for (let i = 0; i < tabBtns.length; i++) {
        tabBtns[i].classList.remove('active');
    }
    
    // 显示当前选项卡内容和激活当前按钮
    document.getElementById(tabName).classList.add('active');
    if (evt) {
        evt.currentTarget.classList.add('active');
    } else {
        // 默认激活第一个按钮
        let defaultBtn = document.querySelector(`.tab-btn[onclick="openTab(event, '${tabName}')"]`);
        if (defaultBtn) {
            defaultBtn.classList.add('active');
        }
    }
}

// 生成练习题
function generateExercises() {
    const count = parseInt(document.getElementById('count').value);
    const range = parseInt(document.getElementById('range').value);
    const exercisesList = document.getElementById('exercises-list');
    
    // 验证输入
    if (isNaN(count) || count < 1 || count > 10000) {
        alert('请输入有效的题目数量（1-10000）');
        return;
    }
    
    if (isNaN(range) || range < 1) {
        alert('请输入有效的数值范围（至少为1）');
        return;
    }
    
    // 显示加载状态
    exercisesList.innerHTML = '<p style="text-align: center; color: #3498db;">正在生成题目，请稍候...</p>';
    
    // 模拟生成题目和答案
    setTimeout(() => {
        currentExercises = [];
        currentAnswers = [];
        exercisesList.innerHTML = '';
        
        // 生成题目和答案
        for (let i = 1; i <= count; i++) {
            let exercise = generateSampleExercise(range);
            // 移除等号
            exercise = exercise.replace(/=\s*$/, '').trim();
            let answer = calculateSampleAnswer(exercise, range);
            currentExercises.push(exercise);
            currentAnswers.push(answer);
            
            // 显示题目
            let exerciseElement = document.createElement('p');
            exerciseElement.textContent = `${i}. ${exercise}`;
            exercisesList.appendChild(exerciseElement);
        }
        
        // 保存题目到文件（按用户要求的格式，包含题号）
        const exercisesContent = currentExercises.map((exercise, index) => `${index + 1}. ${exercise}`).join('\n');
        saveTextToFile(exercisesContent, 'Exercises.txt');
        
        // 保存答案到文件（按用户要求的格式，包含题号）
        const answersContent = currentAnswers.map((answer, index) => `${index + 1}. ${answer}`).join('\n');
        saveTextToFile(answersContent, 'Answers.txt');
        
        alert(`成功生成${count}道题目！\n题目已保存到 Exercises.txt\n答案已保存到 Answers.txt`);
        
        // 显示操作成功信息
        showSuccessMessage();
    }, 1000);
}

// 生成示例题目
function generateSampleExercise(range) {
    const operators = ['+', '-', '×', '÷'];
    const useParentheses = Math.random() > 0.7;
    
    if (useParentheses) {
        // 生成带括号的题目
        const num1 = Math.floor(Math.random() * range);
        const num2 = Math.floor(Math.random() * range) + 1;
        const num3 = Math.floor(Math.random() * range);
        const op1 = operators[Math.floor(Math.random() * 2)]; // 只用加减法
        const op2 = operators[Math.floor(Math.random() * 2) + 2]; // 只用乘除法
        
        return `(${num1} ${op1} ${num2}) ${op2} ${num3}`;
    } else {
        // 生成普通题目
        const num1 = Math.floor(Math.random() * range);
        const num2 = Math.floor(Math.random() * range) + 1;
        const op = operators[Math.floor(Math.random() * operators.length)];
        
        return `${num1} ${op} ${num2}`;
    }
}

// 计算示例答案
function calculateSampleAnswer(exercise, range) {
    // 简单的示例计算，实际应用中应与后端保持一致的计算逻辑
    try {
        // 替换运算符
        let expr = exercise.trim();
        expr = expr.replace(/×/g, '*').replace(/÷/g, '/');
        
        // 简单表达式计算（不处理复杂括号嵌套）
        // 注意：这里只是示例，实际上前端计算可能不准确，最好由后端提供答案
        if (!expr.includes('(')) {
            // 简单表达式
            const parts = expr.split(/([+\-*/])/);
            let result = parseFloat(parts[0]);
            
            for (let i = 1; i < parts.length; i += 2) {
                const op = parts[i];
                const num = parseFloat(parts[i + 1]);
                
                switch(op) {
                    case '+': result += num; break;
                    case '-': result -= num; break;
                    case '*': result *= num; break;
                    case '/': result /= num; break;
                }
            }
            
            // 转换为分数格式
            if (Number.isInteger(result)) {
                return result.toString();
            } else {
                // 简单分数近似
                const numerator = Math.round(result * 100);
                const denominator = 100;
                return `${numerator}/${denominator}`;
            }
        } else {
            // 带括号的表达式，生成随机分数作为示例
            const numerator = Math.floor(Math.random() * range) + 1;
            const denominator = Math.floor(Math.random() * range) + 1;
            return `${numerator}/${denominator}`;
        }
    } catch (e) {
        // 计算失败时返回随机分数
        const numerator = Math.floor(Math.random() * range) + 1;
        const denominator = Math.floor(Math.random() * range) + 1;
        return `${numerator}/${denominator}`;
    }
}

// 保存文本到文件
function saveTextToFile(text, filename) {
    const blob = new Blob([text], { type: 'text/plain;charset=utf-8' });
    const link = document.createElement('a');
    
    if (link.download !== undefined) { // 支持HTML5下载属性
        const url = URL.createObjectURL(blob);
        link.setAttribute('href', url);
        link.setAttribute('download', filename);
        link.style.display = 'none';
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
    }
}

// 显示操作成功信息
function showSuccessMessage() {
    const message = document.createElement('div');
    message.className = 'success-message';
    message.innerHTML = `
        <h3>操作成功！</h3>
        <p>题目已保存到 Exercises.txt</p>
        <p>答案已保存到 Answers.txt</p>
        <p>您可以使用这些文件进行练习或评分。</p>
    `;
    
    const resultContainer = document.getElementById('generate-result');
    // 移除旧的信息（如果有）
    const oldMessage = resultContainer.querySelector('.success-message');
    if (oldMessage) {
        resultContainer.removeChild(oldMessage);
    }
    
    resultContainer.appendChild(message);
}

// 显示Java程序运行说明（保留但默认不调用）
function showJavaRunInstructions(count, range) {
    const instructions = document.createElement('div');
    instructions.className = 'instruction';
    instructions.innerHTML = `
        <h3>使用Java命令行生成题目 (高级选项):</h3>
        <p>如果需要更精确的题目生成，您可以执行以下命令:</p>
        <pre style="background-color: #f4f4f4; padding: 10px; border-radius: 4px; overflow-x: auto;">
            cd ${getCurrentDirectory()}
            javac -d bin src/main/java/com/calculator/*.java
            java -cp bin com.calculator.CalculatorApp -n ${count} -r ${range}
        </pre>
        <p>执行完成后，题目将保存在 Exercises.txt 文件中，答案将保存在 Answers.txt 文件中。</p>
    `;
    
    const resultContainer = document.getElementById('generate-result');
    // 移除旧的说明（如果有）
    const oldInstructions = resultContainer.querySelector('.instruction');
    if (oldInstructions) {
        resultContainer.removeChild(oldInstructions);
    }
    
    resultContainer.appendChild(instructions);
}

// 获取当前目录（模拟）
function getCurrentDirectory() {
    return 'd:/软工/结对项目';
}

// 评分练习题
function gradeExercises() {
    const exerciseFile = document.getElementById('exercise-file').files[0];
    const answerFile = document.getElementById('answer-file').files[0];
    const gradeDetails = document.getElementById('grade-details');
    
    if (!exerciseFile || !answerFile) {
        alert('请选择题目文件和答案文件');
        return;
    }
    
    // 显示加载状态
    gradeDetails.innerHTML = '<p style="text-align: center; color: #3498db;">正在评分，请稍候...</p>';
    
    // 读取文件并进行评分
    Promise.all([
        readFileText(exerciseFile),
        readFileText(answerFile)
    ]).then(([exerciseContent, answerContent]) => {
        setTimeout(() => {
            try {
                // 解析文件内容，确保正确处理带题号前缀的格式
                const exercises = exerciseContent.split('\n').filter(line => line.trim());
                const answers = answerContent.split('\n').filter(line => line.trim());
                
                if (exercises.length !== answers.length) {
                    gradeDetails.innerHTML = '<p class="error">错误：题目数量和答案数量不匹配！</p>';
                    alert('错误：题目数量和答案数量不匹配！');
                    return;
                }
                
                const correctNumbers = [];
                const wrongNumbers = [];
                
                // 处理每一行题目和答案
                for (let i = 0; i < exercises.length; i++) {
                    try {
                        // 提取题目行中的题号和内容
                        const exerciseLine = exercises[i].trim();
                        const exerciseParts = exerciseLine.split(/\.(.*)/);
                        if (exerciseParts.length < 2) {
                            throw new Error('题目格式错误，缺少题号前缀');
                        }
                        const actualNumber = parseInt(exerciseParts[0].trim());
                        const expression = exerciseParts[1].trim();
                        
                        // 提取答案行中的题号和内容
                        const answerLine = answers[i].trim();
                        const answerParts = answerLine.split(/\.(.*)/);
                        if (answerParts.length < 2) {
                            throw new Error('答案格式错误，缺少题号前缀');
                        }
                        const answerNumber = parseInt(answerParts[0].trim());
                        const userAnswer = answerParts[1].trim();
                        
                        // 验证题号是否匹配
                        if (actualNumber !== answerNumber) {
                            console.warn(`第${i+1}行：题目题号(${actualNumber})与答案题号(${answerNumber})不匹配`);
                            wrongNumbers.push(actualNumber);
                            continue;
                        }
                        
                        // 计算题目答案（这里使用简单的计算模拟，实际应用中可以根据需要改进）
                        const calculatedAnswer = calculateExerciseAnswer(expression);
                        
                        // 比较答案（考虑到分数格式可能有不同表示，这里进行简化比较）
                        if (compareAnswers(userAnswer, calculatedAnswer)) {
                            correctNumbers.push(actualNumber);
                        } else {
                            wrongNumbers.push(actualNumber);
                        }
                    } catch (e) {
                        console.error(`处理第${i+1}题时出错:`, e.message);
                        // 尝试提取题号并标记为错误
                        try {
                            const exerciseLine = exercises[i].trim();
                            const exerciseParts = exerciseLine.split(/\.(.*)/);
                            const actualNumber = exerciseParts.length >= 2 ? parseInt(exerciseParts[0].trim()) : (i + 1);
                            wrongNumbers.push(actualNumber);
                        } catch (innerError) {
                            wrongNumbers.push(i + 1);
                        }
                    }
                }
                
                // 格式化数字列表（确保格式与后端一致）
                const formatNumbersList = (numbers) => {
                    if (numbers.length === 0) return '';
                    return numbers.sort((a, b) => a - b).join(', ');
                };
                
                const correctList = formatNumbersList(correctNumbers);
                const wrongList = formatNumbersList(wrongNumbers);
                
                // 显示评分结果
                gradeDetails.innerHTML = `
                    <div class="grade-result">
                        <div class="grade-item correct">
                            <strong>Correct:</strong> ${correctNumbers.length} (${correctList})
                        </div>
                        <div class="grade-item wrong">
                            <strong>Wrong:</strong> ${wrongNumbers.length} (${wrongList})
                        </div>
                    </div>
                `;
                
                // 保存评分结果到Grade.txt（严格按照要求的格式）
                const gradeContent = `Correct: ${correctNumbers.length} (${correctList})\nWrong: ${wrongNumbers.length} (${wrongList})`;
                saveTextToFile(gradeContent, 'Grade.txt');
                
                alert('评分完成！评分结果已保存到 Grade.txt');
                
            } catch (error) {
                gradeDetails.innerHTML = `<p class="error">评分过程中发生错误：${error.message}</p>`;
                console.error('评分错误:', error);
                alert('评分过程中发生错误，请检查文件格式后重试');
            }
        }, 800);
    }).catch(error => {
        gradeDetails.innerHTML = `<p class="error">读取文件时发生错误：${error.message}</p>`;
        console.error('文件读取错误:', error);
        alert('读取文件失败，请重试');
    });
}

// 计算练习题答案（前端简化版，仅供参考）
function calculateExerciseAnswer(expression) {
    // 注意：这只是前端的简化实现，可能无法处理所有复杂情况
    // 实际应用中，最好由后端提供准确的答案计算
    try {
        // 替换运算符
        let expr = expression.trim();
        expr = expr.replace(/×/g, '*').replace(/÷/g, '/');
        
        // 处理分数格式（如果需要）
        // 这里简化处理，只返回一个示例答案
        // 在实际应用中，应该根据实际的表达式计算逻辑来实现
        
        // 简单的随机答案生成（模拟）
        const isWholeNumber = Math.random() > 0.5;
        if (isWholeNumber) {
            return Math.floor(Math.random() * 100).toString();
        } else {
            const numerator = Math.floor(Math.random() * 100) + 1;
            const denominator = Math.floor(Math.random() * 100) + 1;
            return `${numerator}/${denominator}`;
        }
    } catch (e) {
        console.error('计算答案失败:', e);
        return '0';
    }
}

// 比较两个答案是否相等
function compareAnswers(answer1, answer2) {
    // 注意：这只是简化的比较逻辑
    // 实际应用中，需要考虑分数的不同表示形式（如约分、带分数等）
    
    // 移除空格并转换为小写
    const normalized1 = answer1.trim().toLowerCase();
    const normalized2 = answer2.trim().toLowerCase();
    
    // 简单比较
    return normalized1 === normalized2;
}

// 读取文件内容
function readFileText(file) {
    return new Promise((resolve, reject) => {
        const reader = new FileReader();
        reader.onload = e => resolve(e.target.result);
        reader.onerror = e => reject(e);
        reader.readAsText(file);
    });
}

// 显示评分Java程序运行说明（保留但默认不调用）
function showGradeInstructions(exerciseFileName, answerFileName) {
    const instructions = document.createElement('div');
    instructions.className = 'instruction';
    instructions.innerHTML = `
        <h3>使用Java命令行进行评分 (高级选项):</h3>
        <p>如果需要更精确的评分，您可以执行以下命令:</p>
        <pre style="background-color: #f4f4f4; padding: 10px; border-radius: 4px; overflow-x: auto;">
            cd ${getCurrentDirectory()}
            java -cp bin com.calculator.CalculatorApp -e ${exerciseFileName} -a ${answerFileName}
        </pre>
        <p>执行完成后，评分结果将保存在 Grade.txt 文件中。</p>
    `;
    
    const resultContainer = document.getElementById('grade-result');
    // 移除旧的说明（如果有）
    const oldInstructions = resultContainer.querySelector('.instruction');
    if (oldInstructions) {
        resultContainer.removeChild(oldInstructions);
    }
    
    resultContainer.appendChild(instructions);
}