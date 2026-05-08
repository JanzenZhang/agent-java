package com.agent.tool.impl;

import com.agent.tool.Tool;
import com.agent.tool.ToolResult;

public class CalculatorTool {

    @Tool(name = "calculate", description = "执行数学计算表达式，支持加减乘除和小括号，例如: 2+3*4 或 (1+2)*3")
    public ToolResult calculate(String expression) {
        try {
            double result = evaluate(expression);
            return ToolResult.success(expression + " = " + formatResult(result));
        } catch (Exception e) {
            return ToolResult.error("计算失败: " + e.getMessage());
        }
    }

    private double evaluate(String expr) {
        return new Parser(expr).parseExpression();
    }

    private String formatResult(double d) {
        if (d == (long) d) return String.valueOf((long) d);
        return String.valueOf(Math.round(d * 10000.0) / 10000.0);
    }

    private static class Parser {
        private final String input;
        private int pos;

        Parser(String input) {
            this.input = input.replaceAll("\\s+", "");
            this.pos = 0;
        }

        double parseExpression() {
            double left = parseTerm();
            while (pos < input.length()) {
                char op = input.charAt(pos);
                if (op == '+' || op == '-') {
                    pos++;
                    double right = parseTerm();
                    left = (op == '+') ? left + right : left - right;
                } else {
                    break;
                }
            }
            return left;
        }

        double parseTerm() {
            double left = parseFactor();
            while (pos < input.length()) {
                char op = input.charAt(pos);
                if (op == '*' || op == '/') {
                    pos++;
                    double right = parseFactor();
                    if (op == '*') left *= right;
                    else {
                        if (right == 0) throw new ArithmeticException("除以零");
                        left /= right;
                    }
                } else {
                    break;
                }
            }
            return left;
        }

        double parseFactor() {
            if (pos >= input.length()) throw new IllegalArgumentException("表达式不完整");

            char c = input.charAt(pos);
            if (c == '(') {
                pos++;
                double val = parseExpression();
                if (pos >= input.length() || input.charAt(pos) != ')') {
                    throw new IllegalArgumentException("缺少右括号");
                }
                pos++;
                return val;
            }

            if (c == '+') { pos++; return parseFactor(); }
            if (c == '-') { pos++; return -parseFactor(); }

            StringBuilder sb = new StringBuilder();
            while (pos < input.length() && (Character.isDigit(input.charAt(pos)) || input.charAt(pos) == '.')) {
                sb.append(input.charAt(pos));
                pos++;
            }
            if (sb.length() == 0) throw new IllegalArgumentException("期望数字，但得到: " + c);
            return Double.parseDouble(sb.toString());
        }
    }
}
