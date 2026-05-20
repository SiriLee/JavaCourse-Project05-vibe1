# 继承与组合基础 Vibe-coding
## 项目结构
```text
src/
├── main/java/model/          // 模型层：核心数据类
│   ├── Person.java
│   ├── Student.java
│   ├── Teacher.java
│   ├── Name.java
│   ├── Gender.java
│   └── Course.java
│
├── main/java/service/        // 服务层：业务逻辑
│   ├── EnrollmentManager.java
│   └── SimulationEngine.java
│
└── test/java                 // 入口
    ├── Main01.java
│   └── Main02.java
```
## Question16
### 任务要求
构建学生与课程的双向关联模型，保证数据一致性，支持选课人数限制，并实现选课管理类。
### Vibe-coding记录
- [chat16.json](chat\chat16.json)
### 源代码
- [Student.java](src\main\java\model\Student.java)
- [Course.java](src\main\java\model\Course.java)
- [EnrollmentManager.java](src\main\java\service\EnrollmentManager.java)
- [Main01.java](src\test\java\Main01.java)
### 发现的问题与修改

1. **无限递归风险**  
   AI 最初在 `Student.addCourse()` 中直接调用 `course.addStudent(this)`，而 `Course.addStudent()` 又调用 `student.addCourse(this)`，导致相互递归。  
   **修改**：在两个方法内部先检查集合是否已包含对方，仅在未包含时调用对方的对应方法。

2. **人数限制检查位置**  
   初始版本只在 `Course.addStudent()` 中检查人数，但 `EnrollmentManager.enroll()` 未做前置检查。  
   **修改**：在 `enroll()` 中先调用 `course.isFull()`，若满则直接返回 false，避免进入双向添加流程。

3. **删除时的一致性**  
   AI 生成的 `removeCourse()` 和 `removeStudent()` 未正确处理边界情况（如删除不存在的课程）。  
   **修改**：在删除前使用 `contains()` 检查，并返回 boolean 表示是否成功。

### 最终代码关键片段（已整合）

```java
// Course.java 中的 addStudent 方法（修正后）
public boolean addStudent(Student student) {
        if (student == null || students.contains(student)) {
            return false;
        }
        if (isFull()) {
            return false;
        }
        if (!student.addCourseInternal(this)) {
            return false;
        }
        students.add(student);
        return true;
    }
```
### 模拟运行示例
```cmd
javac -encoding utf-8 -d out -sourcepath src src\test\java\Main01.java

java -cp out test.java.Main01
```
```
选课结果：
张三 -> Java基础 : 成功
李四 -> Java基础 : 成功
王五 -> Java基础 : 失败（课程已满或已选过）
张三 -> 数据结构 : 成功
李四 -> 数据结构 : 成功
王五 -> 数据结构 : 失败（课程已满或已选过）

学生选课信息：
学生：张三（S001）
  - Java基础 | 课程编号：C001 | 已选人数：2/2
  - 数据结构 | 课程编号：C002 | 已选人数：2/2
学生：李四（S002）
  - Java基础 | 课程编号：C001 | 已选人数：2/2
  - 数据结构 | 课程编号：C002 | 已选人数：2/2
学生：王五（S003）
  暂无已选课程

课程选课信息：
课程：Java基础（C001）
  选课人数：2/2
  - 张三 | 学号：S001
  - 李四 | 学号：S002
课程：数据结构（C002）
  选课人数：2/2
  - 张三 | 学号：S001
  - 李四 | 学号：S002
```

## Question17
### 任务要求
为 Person 体系增加精力、饥饿度、心情等状态，实现时间引擎驱动状态自动演化，并基于阈值触发行为（吃饭、睡觉）。体现多态性（Student / Teacher 行为差异）。
### Vibe-coding记录
- [chat17.json](chat\chat17.json)
### 源代码
- [Person.java](src\main\java\model\Person.java)
- [Student.java](src\main\java\model\Student.java)
- [Teacher.java](src\main\java\model\Teacher.java)
- [SimulationEngine.java](src\main\java\service\SimulationEngine.java)
- [Main02.java](src\test\java\Main02.java)

### 发现的问题与修改

1. **状态更新与行为触发的顺序错误**  
   AI 最初在 `tick()` 中先触发行为再调用 `updateState()`，导致行为修改的状态又被 `updateState()` 覆盖。  
   **修改**：明确顺序：先 `updateState()`（自然变化），再检查阈值触发行为（行为立即修改状态）。

2. **同一 tick 内重复触发**  
   当 `eat()` 降低饥饿后，如果饥饿仍然 ≥80（例如初始 95，减少 30 后仍为 65），不符合再次触发条件；但 AI 没有处理 “触发后本 tick 不再检查同一条件”。由于我们阈值设置为 `>=80` 且 `eat()` 减少 30，一般不会重复，但为了鲁棒性，在触发后增加标志 `hasEatenThisTick`。  
   **修改**：在 `SimulationEngine` 中为每个 Person 增加临时布尔标志，每 tick 重置。

3. **连续睡眠限制的实现**  
   AI 最初添加了静态计数器，导致所有 Person 共享。  
   **修改**：在 `Person` 类中添加 `sleepCount` 实例变量，每次睡眠时 `++`，在 `tick()` 末尾重置（或限制连续睡眠次数，若超过则跳过睡眠行为）。

4. **精力检查导致 `work()` 完全失效**  
   设置 `if (energy < 5) return` 后，低精力人物无法工作，但模拟中长期睡眠后仍不工作。合理，因此保留。同时增加提示信息。
### 最终代码关键片段
```java
// SimulationEngine.tick() 核心逻辑（修正后）
public void tick() {
    for (Person person : people) {
        boolean sleptThisTick = false;
        person.updateState();

        if (person.getHunger() >= 80 && !person.getHasEatenThisTick()) {
            System.out.println(person.getName() + " 饿了，开始吃饭。");
            person.eat();
            person.setHasEatenThisTick(true);
            person.resetConsecutiveSleepCount();
        } else if (person.getEnergy() <= 20) {
            if (person.getConsecutiveSleepCount() < 2) {
                System.out.println(person.getName() + " 太累了，开始睡觉。");
                person.sleep();
                if (person.getEnergy() > 20) {
                    person.incrementConsecutiveSleepCount();
                    sleptThisTick = true;
                }
            }
        }

        if (!sleptThisTick) {
            person.resetConsecutiveSleepCount();
        }
    }

    for (Person person : people) {
        person.setHasEatenThisTick(false);
    }
}
```
### 模拟运行示例
```cmd
javac -encoding utf-8 -d out -sourcepath src src\test\java\Main02.java

java -cp out test.java.Main02
```
```
多态演示：
张三 正在学习。
李四 正在授课。

模拟开始：
Hour 1:
张三(Student) - energy:67 hunger:43 mood:76
李四(Teacher) - energy:52 hunger:51 mood:64

Hour 2:
张三(Student) - energy:64 hunger:48 mood:77
李四(Teacher) - energy:49 hunger:56 mood:65

Hour 3:
张三(Student) - energy:61 hunger:53 mood:78
李四(Teacher) - energy:46 hunger:61 mood:66

Hour 4:
张三(Student) - energy:58 hunger:58 mood:79
李四(Teacher) - energy:43 hunger:66 mood:67

Hour 5:
张三(Student) - energy:55 hunger:63 mood:80
李四(Teacher) - energy:40 hunger:71 mood:68

Hour 6:
张三(Student) - energy:52 hunger:68 mood:81
李四(Teacher) - energy:37 hunger:76 mood:69

Hour 7:
李四 饿了，开始吃饭。
张三(Student) - energy:49 hunger:73 mood:82
李四(Teacher) - energy:39 hunger:51 mood:77

Hour 8:
张三(Student) - energy:46 hunger:78 mood:83
李四(Teacher) - energy:36 hunger:56 mood:78

Hour 9:
张三 饿了，开始吃饭。
张三(Student) - energy:48 hunger:53 mood:91
李四(Teacher) - energy:33 hunger:61 mood:79

Hour 10:
张三(Student) - energy:45 hunger:58 mood:92
李四(Teacher) - energy:30 hunger:66 mood:80

Hour 11:
张三(Student) - energy:42 hunger:63 mood:93
李四(Teacher) - energy:27 hunger:71 mood:81

Hour 12:
张三(Student) - energy:39 hunger:68 mood:94
李四(Teacher) - energy:24 hunger:76 mood:82

Hour 13:
李四 饿了，开始吃饭。
张三(Student) - energy:36 hunger:73 mood:95
李四(Teacher) - energy:26 hunger:51 mood:90

Hour 14:
张三(Student) - energy:33 hunger:78 mood:96
李四(Teacher) - energy:23 hunger:56 mood:91

Hour 15:
张三 饿了，开始吃饭。
李四 太累了，开始睡觉。
张三(Student) - energy:35 hunger:53 mood:100
李四(Teacher) - energy:60 hunger:66 mood:94

Hour 16:
张三(Student) - energy:32 hunger:58 mood:100
李四(Teacher) - energy:57 hunger:71 mood:95

Hour 17:
张三(Student) - energy:29 hunger:63 mood:100
李四(Teacher) - energy:54 hunger:76 mood:96

Hour 18:
李四 饿了，开始吃饭。
张三(Student) - energy:26 hunger:68 mood:100
李四(Teacher) - energy:56 hunger:51 mood:100

Hour 19:
张三(Student) - energy:23 hunger:73 mood:100
李四(Teacher) - energy:53 hunger:56 mood:100

Hour 20:
张三 太累了，开始睡觉。
张三(Student) - energy:60 hunger:83 mood:100
李四(Teacher) - energy:50 hunger:61 mood:100

Hour 21:
张三 饿了，开始吃饭。
张三(Student) - energy:62 hunger:58 mood:100
李四(Teacher) - energy:47 hunger:66 mood:100

Hour 22:
张三(Student) - energy:59 hunger:63 mood:100
李四(Teacher) - energy:44 hunger:71 mood:100

Hour 23:
张三(Student) - energy:56 hunger:68 mood:100
李四(Teacher) - energy:41 hunger:76 mood:100

Hour 24:
李四 饿了，开始吃饭。
张三(Student) - energy:53 hunger:73 mood:100
李四(Teacher) - energy:43 hunger:51 mood:100

模拟结束后的最终状态：
张三(Student) - energy:53 hunger:73 mood:100
李四(Teacher) - energy:43 hunger:51 mood:100
```