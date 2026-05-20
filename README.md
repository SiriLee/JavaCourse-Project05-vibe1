# 继承与组合基础 Vibe-coding

## Question16
### 任务要求
构建学生与课程的双向关联模型，保证数据一致性，支持选课人数限制，并实现选课管理类。
### Vibe-coding记录
- [chat16.json](chat\chat16.json)
### 源代码
- [Student.java](src\main\java\model\Student.java)
- [Course.java](src\main\java\model\Course.java)
- [EnrollmentManager.java](src\main\java\service\EnrollmentManager.java)
- [Main.java](src\test\java\Main.java)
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

---

```text
src/
├── model/          // 模型层：核心数据类
│   ├── Person.java
│   ├── Student.java
│   ├── Teacher.java
│   ├── Name.java
│   ├── Gender.java
│   └── Course.java
│
├── service/        // 服务层：业务逻辑
│   ├── EnrollmentManager.java
│   └── SimulationEngine.java
│
└── test/           // 入口
    └── Main.java
```

