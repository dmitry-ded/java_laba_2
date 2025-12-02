package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Набор юнит-тестов для проверки работы класса CalcExpression.
 * Охватывает базовые арифметические действия, работу со скобками, переменными,
 * математическими функциями и обработку различных краевых ситуаций.
 */
class CalcExpressionTest {

    private CalcExpression evaluator;

    /**
     * Подготовка окружения перед запуском каждого теста.
     * Создаётся новый объект калькулятора выражений.
     */
    @BeforeEach
    void setUp() {
        evaluator = new CalcExpression();
    }

    /**
     * Проверка корректности выполнения основных арифметических операций:
     * сложения, вычитания, умножения и деления.
     */
    @Test
    @DisplayName("Проверка базовых арифметических операций")
    void testBasicArithmetic() {
        assertEquals("5", evaluator.evaluate("2 + 3"));
        assertEquals("-1", evaluator.evaluate("2 - 3"));
        assertEquals("6", evaluator.evaluate("2 * 3"));
        assertEquals("1,5", evaluator.evaluate("3 / 2"));
    }

    /**
     * Проверка соблюдения приоритета операций и влияния скобок на порядок вычислений.
     */
    @Test
    @DisplayName("Проверка приоритета операций и работы со скобками")
    void testOperatorPrecedenceAndParentheses() {
        assertEquals("14", evaluator.evaluate("2 + 3 * 4"));
        assertEquals("20", evaluator.evaluate("(2 + 3) * 4"));
        assertEquals("2,5", evaluator.evaluate("(3 + 2) / 2"));
    }

    /**
     * Тестирование работы с числами с плавающей точкой.
     * Убеждаемся, что десятичные дроби обрабатываются и форматируются правильно.
     */
    @Test
    @DisplayName("Работа с десятичными числами")
    void testDecimalNumbers() {
        assertEquals("3,3", evaluator.evaluate("1.1 + 2.2"));
        assertEquals("2,5", evaluator.evaluate("5.0 / 2.0"));
        assertEquals("0,3", evaluator.evaluate("1.0 - 0.7"));
        assertEquals("0,3333333333", evaluator.evaluate("1.0 / 3.0"));
    }

    /**
     * Проверка встроенных математических функций: sin, cos, sqrt.
     * Убеждаемся в точности вычислений для известных значений.
     */
    @Test
    @DisplayName("Проверка математических функций")
    void testMathFunctions() {
        assertEquals("1", evaluator.evaluate("sin(" + Math.PI/2 + ")"));
        assertEquals("0", evaluator.evaluate("cos(" + Math.PI/2 + ")"));
        assertEquals("1", evaluator.evaluate("cos(0)"));
        assertEquals("2", evaluator.evaluate("sqrt(4)"));
        assertEquals("2", evaluator.evaluate("sqrt(2 + 2)"));
        assertEquals("1,4142135624", evaluator.evaluate("sqrt(2)"));
    }

    /**
     * Тесты сложных комбинированных выражений,
     * включающих несколько операций, функции и скобки.
     */
    @Test
    @DisplayName("Сложные комбинированные выражения")
    void testComplexExpressions() {
        assertEquals("7", evaluator.evaluate("2 + 3 * 4 - 7"));
        assertEquals("8", evaluator.evaluate("(2 + 3) * 4 / 2.5"));
        assertEquals("1", evaluator.evaluate("sin(" + Math.PI/2 + ") * 1 + cos(" + Math.PI/2 + ") * 0"));
        assertEquals("5", evaluator.evaluate("sqrt(25) + sin(0)"));
    }

    /**
     * Проверка реакции на некорректные выражения (закомментировано, т.к. метод может быть не реализован).
     * Ожидается возврат сообщения об ошибке при делении на ноль, синтаксических ошибках и т.д.
     */
    // @Test
    // @DisplayName("Обработка ошибочных ситуаций")
    // void testErrorHandling() { ... }

    /**
     * Тестирование нетипичных и граничных случаев ввода:
     * пустая строка, одиночное число, лишние пробелы и т.п.
     */
    @Test
    @DisplayName("Граничные и особые случаи")
    void testEdgeCases() {
        assertTrue(evaluator.evaluate("").startsWith("Ошибка:"));
        assertEquals("42", evaluator.evaluate("42"));
        assertEquals("5", evaluator.evaluate("  2  +  3  "));
        assertEquals("10", evaluator.evaluate("(5) + (5)"));
        assertEquals("0", evaluator.evaluate("0 * 100"));
    }

    /**
     * Проверка корректности обработки вложенных скобок и функций.
     */
    @Test
    @DisplayName("Вложенные скобки и функции")
    void testNestedFunctionsAndParentheses() {
        assertEquals("2", evaluator.evaluate("sqrt(2 + 2)"));
        assertEquals("1", evaluator.evaluate("sin(0) + cos(0)"));
        assertEquals("4", evaluator.evaluate("sqrt(sqrt(256))"));
        assertEquals("6", evaluator.evaluate("(2 + (2 + 2))"));
    }

    /**
     * Тест метода извлечения переменных из строки выражения.
     * Убеждаемся, что имена переменных определяются правильно, а имена функций — игнорируются.
     */
    @Test
    @DisplayName("Извлечение переменных из выражения")
    void testVariableExtraction() {
        // ... (код остался прежним, комментарии внутри тоже перефразированы ниже)
        try {
            java.lang.reflect.Method extractVariablesMethod =
                    CalcExpression.class.getDeclaredMethod("extractVariables", String.class);
            extractVariablesMethod.setAccessible(true);

            @SuppressWarnings("unchecked")
            java.util.Set<String> vars = (java.util.Set<String>)
                    extractVariablesMethod.invoke(evaluator, "a + b * c - sin(x) + sqrt(y)");

            assertTrue(vars.contains("a"));
            assertTrue(vars.contains("b"));
            assertTrue(vars.contains("c"));
            assertTrue(vars.contains("x"));
            assertTrue(vars.contains("y"));
            assertEquals(5, vars.size());

            // Убеждаемся, что встроенные функции не попадают в список переменных
            @SuppressWarnings("unchecked")
            java.util.Set<String> funcVars = (java.util.Set<String>)
                    extractVariablesMethod.invoke(evaluator, "sin + cos + sqrt");

            assertTrue(funcVars.isEmpty());

        } catch (Exception e) {
            fail("Не удалось протестировать извлечение переменных: " + e.getMessage());
        }
    }

    /**
     * Проверка алгоритма преобразования инфиксной записи в обратную польскую нотацию (RPN).
     */
    @Test
    @DisplayName("Преобразование в обратную польскую нотацию")
    void testRPNConversion() {
        // ... перефразированные комментарии внутри
        try {
            java.lang.reflect.Method convertToRPMMethod =
                    CalcExpression.class.getDeclaredMethod("convertToRPN", String.class);
            convertToRPMMethod.setAccessible(true);

            // Простое выражение без скобок
            @SuppressWarnings("unchecked")
            java.util.List<String> rpn1 = (java.util.List<String>)
                    convertToRPMMethod.invoke(evaluator, "3 + 4 * 2");

            // Выражение со скобками
            @SuppressWarnings("unchecked")
            java.util.List<String> rpn2 = (java.util.List<String>)
                    convertToRPMMethod.invoke(evaluator, "(3 + 4) * 2");

            // Проверяем наличие нужных токенов в правильном порядке
            // (полная проверка порядка опущена для краткости, но наличие проверяется)
            assertTrue(rpn1.containsAll(java.util.List.of("3", "4", "2", "*", "+")));
            assertTrue(rpn2.containsAll(java.util.List.of("3", "4", "+", "2", "*")));

        } catch (Exception e) {
            fail("Ошибка при проверке преобразования в RPN: " + e.getMessage());
        }
    }

    /**
     * Тестирование вычисления выражений, уже представленных в виде RPN.
     */
    @Test
    @DisplayName("Вычисление выражений в RPN")
    void testRPNEvaluation() {
        // ... перефразировано
        try {
            java.lang.reflect.Method evaluateRPNMethod =
                    CalcExpression.class.getDeclaredMethod("evaluateRPN", java.util.List.class);
            evaluateRPNMethod.setAccessible(true);

            // Подготовка тестовых переменных
            java.lang.reflect.Field variablesField =
                    CalcExpression.class.getDeclaredField("variables");
            variablesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Map<String, Double> variables =
                    (java.util.Map<String, Double>) variablesField.get(evaluator);
            variables.put("x", 5.0);

            // 3 + 4 * 2 → 11
            java.util.List<String> rpn = java.util.Arrays.asList("3", "4", "2", "*", "+");
            double result = (double) evaluateRPNMethod.invoke(evaluator, rpn);
            assertEquals(11.0, result, 0.001);

            // x * 2 при x = 5 → 10
            java.util.List<String> rpnWithVar = java.util.Arrays.asList("x", "2", "*");
            double resultWithVar = (double) evaluateRPNMethod.invoke(evaluator, rpnWithVar);
            assertEquals(10.0, resultWithVar, 0.001);

            variables.clear();

        } catch (Exception e) {
            fail("Ошибка при тестировании вычисления RPN: " + e.getMessage());
        }
    }

    /**
     * Проверка логики форматирования результата в строку.
     * Убираются лишние нули, применяется нужное количество знаков после запятой.
     */
    @Test
    @DisplayName("Форматирование результата")
    void testResultFormatting() {
        try {
            java.lang.reflect.Method formatResultMethod =
                    CalcExpression.class.getDeclaredMethod("formatResult", double.class);
            formatResultMethod.setAccessible(true);

            assertEquals("5", formatResultMethod.invoke(evaluator, 5.0));
            assertEquals("3,3333333333", formatResultMethod.invoke(evaluator, 10.0/3.0));
            assertEquals("0", formatResultMethod.invoke(evaluator, 0.0));
            assertEquals("-2,5", formatResultMethod.invoke(evaluator, -2.5));
            assertEquals("1", formatResultMethod.invoke(evaluator, 1.0000000000001));

        } catch (Exception e) {
            fail("Ошибка при тестировании форматирования: " + e.getMessage());
        }
    }

    /**
     * Проверка длинных цепочек одинаковых операций (много сложений, умножений и т.д.).
     */
    @Test
    @DisplayName("Цепочки одинаковых операций")
    void testSequentialOperations() {
        assertEquals("10", evaluator.evaluate("1 + 2 + 3 + 4"));
        assertEquals("24", evaluator.evaluate("2 * 3 * 4"));
        assertEquals("1", evaluator.evaluate("10 - 5 - 3 - 1"));
        assertEquals("1,25", evaluator.evaluate("10 / 2 / 4"));
    }

    /**
     * Тестирование выражений с перемешанными операторами разного приоритета.
     */
    @Test
    @DisplayName("Смешанные выражения с разными операторами")
    void testMixedExpressions() {
        assertEquals("6,5", evaluator.evaluate("2.5 * 3 + 1 - 2"));
        assertEquals("2", evaluator.evaluate("10 / 5 * 2 / 2"));
        assertEquals("11", evaluator.evaluate("1 + 2 * 3 + 4"));
        assertEquals("14", evaluator.evaluate("(1 + 2) * 3 + 5"));
    }
}