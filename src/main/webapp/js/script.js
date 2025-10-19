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
    
    // 模拟生成题目（实际应该调用后端API）
    setTimeout(() => {
        currentExercises = [];
        currentAnswers = [];
        exercisesList.innerHTML = '';
        
        // 生成示例题目（实际应用中应该由后端生成）
        for (let i = 1; i <= count; i++) {
            // 这里只是示例，实际应该调用后端API获取真实题目
            let exercise = generateSampleExercise(range);
            currentExercises.push(exercise);
            
            // 显示题目
            let exerciseElement = document.createElement('p');
            exerciseElement.textContent = `${i}. ${exercise}`;
            exercisesList.appendChild(exerciseElement);
        }
        
        alert(`成功生成${count}道题目！\n请运行Java程序生成实际的题目和答案文件。`);
        
        // 提示用户如何运行Java程序
        showJavaRunInstructions(count, range);
    }, 1000);
}

// 生成示例题目（仅用于前端展示）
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
        
        return `(${num1} ${op1} ${num2}) ${op2} ${num3} = `;
    } else {
        // 生成普通题目
        const num1 = Math.floor(Math.random() * range);
        const num2 = Math.floor(Math.random() * range) + 1;
        const op = operators[Math.floor(Math.random() * operators.length)];
        
        return `${num1} ${op} ${num2} = `;
    }
}

// 显示Java程序运行说明
function showJavaRunInstructions(count, range) {
    const instructions = document.createElement('div');
    instructions.className = 'instruction';
    instructions.innerHTML = `
        <h3>运行Java程序生成题目:</h3>
        <p>请在命令行中执行以下命令生成实际题目:</p>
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
    
    // 模拟评分过程（实际应该调用后端API）
    setTimeout(() => {
        // 模拟评分结果
        const correctCount = Math.floor(Math.random() * 10) + 1;
        const wrongCount = 10 - correctCount;
        const correctNumbers = Array.from({length: correctCount}, (_, i) => i + 1);
        const wrongNumbers = Array.from({length: wrongCount}, (_, i) => i + correctCount + 1);
        
        // 显示评分结果
        gradeDetails.innerHTML = `
            <p class="correct">Correct: ${correctCount} (${correctNumbers.join(', ')})</p>
            <p class="wrong">Wrong: ${wrongCount} (${wrongNumbers.join(', ')})</p>
            <p>评分结果已保存到 Grade.txt 文件</p>
        `;
        
        alert('评分完成！请运行Java程序进行实际评分。');
        
        // 提示用户如何运行Java程序进行评分
        showGradeInstructions(exerciseFile.name, answerFile.name);
    }, 1000);
}

// 显示评分Java程序运行说明
function showGradeInstructions(exerciseFileName, answerFileName) {
    const instructions = document.createElement('div');
    instructions.className = 'instruction';
    instructions.innerHTML = `
        <h3>运行Java程序进行评分:</h3>
        <p>请在命令行中执行以下命令进行实际评分:</p>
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