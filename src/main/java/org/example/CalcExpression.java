package org.example;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Класс реализует калькулятoр математических выражений с поддержкой:
 * арифметических операций, скобок, встроенных функций (sin, cos, sqrt),
 * а также пользовательских переменных, значения которых запрашиваются интерактивно.
 * Для вычисления используется алгоритм преобразования в обратную польскую нотацию (RPN).
 */
public class CalcExpression {

    /** Хранилище значений переменных, введённых пользователем в текущей сессии. */
    private final Map<String, Double> variables = new HashMap<>();

    /** Словарь доступных математических функций (sin, cos, sqrt). */
    private final Map<String, MathFunction> functions = new HashMap<>();

    /**
     * Функциональный интерфейс, описывающий математическую функцию от одного аргумента.
     */
    @FunctionalInterface
    interface MathFunction {
        /** Вычисляет значение функции для заданного аргумента. */
        double apply(double x);
    }

    /**
     * Инициализирует калькулятор и регистрирует стандартные математические функции.
     */
    public CalcExpression() {
        functions.put("sin", Math::sin);
        functions.put("cos", Math::cos);
        functions.put("sqrt", Math::sqrt);
    }

    /**
     * Основной метод — вычисляет значение переданного математического выражения.
     * При обнаружении переменных запрашивает их значения через консоль.
     *
     * @param expression строковое представление выражения
     * @return строка с результатом или сообщение об ошибке
     */
    public String evaluate(String expression) {
        try {
            // Определяем, какие переменные используются
            Set<String> usedVars = extractVariables(expression);

            // Запрашиваем значения для ещё неизвестных переменных
            Scanner scanner = new Scanner(System.in);
            for (String var : usedVars) {
                if (!variables.containsKey(var)) {
                    System.out.print("Введите значение для переменной " + var + ": ");
                    double value = scanner.nextDouble();
                    variables.put(var, value);
                }
            }

            // Преобразуем в RPN и вычисляем
            List<String> rpn = convertToRPN(expression);
            double result = evaluateRPN(rpn);

            return formatResult(result);
        } catch (Exception e) {
            return "Ошибка: " + e.getMessage();
        }
    }

    /**
     * Приводит числовой результат к человекочитаемому виду:
     * убирает лишние нули, превращает целые числа в целые строки.
     */
    private String formatResult(double result) {
        if (Math.abs(result - Math.round(result)) < 1e-10) {
            return String.valueOf(Math.round(result));
        }

        String formatted = String.format("%.10f", result)
                .replaceAll("0*$", "")      // убираем конечные нули
                .replaceAll("\\.$", "");    // убираем точку, если она осталась в конце
        return formatted.isEmpty() ? "0" : formatted;
    }

    /**
     * Находит все идентификаторы в выражении и возвращает только те,
     * которые не являются названиями встроенных функций.
     */
    private Set<String> extractVariables(String expression) {
        Set<String> vars = new HashSet<>();
        Matcher matcher = Pattern.compile("\\b[a-zA-Z]+\\b").matcher(expression);

        while (matcher.find()) {
            String identifier = matcher.group();
            if (!functions.containsKey(identifier)) {
                vars.add(identifier);
            }
        }
        return vars;
    }

    /**
     * Преобразует инфиксное выражение в список токенов обратной польской нотации (RPN)
     * с помощью алгоритма «сортировочной станции» (shunting yard).
     *
     * @throws IllegalArgumentException при синтаксических ошибках или несбалансированных скобках
     */
    private List<String> convertToRPN(String expression) {
        List<String> output = new ArrayList<>();
        Stack<String> stack = new Stack<>();
        StringBuilder numberBuf = new StringBuilder();
        StringBuilder identBuf = new StringBuilder();

        for (int i = 0; i < expression.length(); i++) {
            char ch = expression.charAt(i);
            if (Character.isWhitespace(ch)) continue;

            if (Character.isDigit(ch) || ch == '.') {
                numberBuf.append(ch);
            } else if (Character.isLetter(ch)) {
                identBuf.append(ch);
            } else {
                flushNumberBuffer(numberBuf, output);
                flushIdentifierBuffer(identBuf, output, stack, functions);

                if (ch == '(') {
                    stack.push("(");
                } else if (ch == ')') {
                    popUntilLeftParen(stack, output);
                    if (!stack.isEmpty() && functions.containsKey(stack.peek())) {
                        output.add(stack.pop()); // выталкиваем функцию после закрывающей скобки
                    }
                } else if (isOperator(String.valueOf(ch))) {
                    handleOperator(ch, stack, output);
                }
            }
        }

        // Обрабатываем остатки после завершения строки
        flushNumberBuffer(numberBuf, output);
        flushIdentifierBuffer(identBuf, output, stack, functions);

        // Выгружаем оставшиеся операторы
        while (!stack.isEmpty()) {
            String token = stack.pop();
            if ("(".equals(token)) {
                throw new IllegalArgumentException("Несбалансированные скобки");
            }
            output.add(token);
        }

        return output;
    }

    /** Вспомогательный метод — добавляет накопленное число в выходную очередь. */
    private void flushNumberBuffer(StringBuilder buf, List<String> output) {
        if (buf.length() > 0) {
            output.add(buf.toString());
            buf.setLength(0);
        }
    }

    /** Вспомогательный метод — обрабатывает накопленный идентификатор (переменная или функция). */
    private void flushIdentifierBuffer(StringBuilder buf, List<String> output,
                                       Stack<String> stack, Map<String, MathFunction> functions) {
        if (buf.length() > 0) {
            String token = buf.toString();
            if (functions.containsKey(token)) {
                stack.push(token);
            } else {
                output.add(token);
            }
            buf.setLength(0);
        }
    }

    /** Обработка закрывающей скобки — выталкивает всё до соответствующей открывающей. */
    private void popUntilLeftParen(Stack<String> stack, List<String> output) {
        while (!stack.isEmpty() && !stack.peek().equals("(")) {
            output.add(stack.pop());
        }
        if (stack.isEmpty()) {
            throw new IllegalArgumentException("Несбалансированные скобки");
        }
        stack.pop(); // удаляем саму '('
    }

    /** Обработка оператора с учётом унарного минуса и приоритета. */
    private void handleOperator(char opChar, Stack<String> stack, List<String> output) {
        String op = String.valueOf(opChar);

        // Обнаруживаем унарный минус
        boolean isUnaryMinus = op.equals("-") && (output.isEmpty() ||
                isOperator(output.get(output.size() - 1)) ||
                "(".equals(output.get(output.size() - 1)));

        if (isUnaryMinus) {
            output.add("0"); // превращаем «-x» в «0 - x»
        }

        while (!stack.isEmpty() && isOperator(stack.peek()) &&
                getPrecedence(stack.peek()) >= getPrecedence(op)) {
            output.add(stack.pop());
        }
        stack.push(op);
    }

    /**
     * Вычисляет значение RPN-последовательности.
     *
     * @throws IllegalArgumentException при недостатке операндов, делении на ноль и т.п.
     */
    private double evaluateRPN(List<String> rpn) {
        Stack<Double> stack = new Stack<>();

        for (String token : rpn) {
            if (isNumeric(token)) {
                stack.push(Double.parseDouble(token));
            } else if (variables.containsKey(token)) {
                stack.push(variables.get(token));
            } else if (functions.containsKey(token)) {
                if (stack.isEmpty()) {
                    throw new IllegalArgumentException("Нет аргумента для функции " + token);
                }
                double arg = stack.pop();
                double res = functions.get(token).apply(arg);
                if (Double.isNaN(res)) {
                    throw new IllegalArgumentException("Недопустимый аргумент для функции " + token);
                }
                stack.push(res);
            } else if (isOperator(token)) {
                if (stack.size() < 2) {
                    throw new IllegalArgumentException("Недостаточно операндов для " + token);
                }
                double b = stack.pop();
                double a = stack.pop();

                double result = switch (token) {
                    case "+" -> a + b;
                    case "-" -> a - b;
                    case "*" -> a * b;
                    case "/" -> {
                        if (b == 0) throw new IllegalArgumentException("Деление на ноль");
                        yield a / b;
                    }
                    default -> throw new IllegalArgumentException("Неизвестный оператор: " + token);
                };

                if (Double.isNaN(result) || Double.isInfinite(result)) {
                    throw new IllegalArgumentException("Некорректный результат операции");
                }
                stack.push(result);
            } else {
                throw new IllegalArgumentException("Неизвестный токен: " + token);
            }
        }

        if (stack.size() != 1) {
            throw new IllegalArgumentException("Выражение составлено некорректно");
        }
        return stack.pop();
    }

    /** Проверяет, можно ли преобразовать строку в число. */
    private boolean isNumeric(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Определяет, является ли строка одним из четырёх арифметических операторов. */
    private boolean isOperator(String str) {
        return "+-*/".contains(str);
    }

    /** Возвращает приоритет оператора (чем выше — тем раньше выполняется). */
    private int getPrecedence(String operator) {
        return switch (operator) {
            case "+", "-" -> 1;
            case "*", "/" -> 2;
            default -> 0;
        };
    }
}