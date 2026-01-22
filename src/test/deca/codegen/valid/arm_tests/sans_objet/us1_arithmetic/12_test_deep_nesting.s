.data
str_0: .asciz "Deep nesting result="

.text
.global main
main:
@ ARM Main program
	PUSH {R4, R5, R6, R7}
@ Saving callee-saved registers (R4-R7)
	SUB SP, SP, #16
@ Start of ARM Main code
@ Declarations of variables:
	MOV R2, #2
	STR R2, [SP, #0]
	MOV R2, #3
	STR R2, [SP, #4]
	LDR R2, [SP, #0]
	LDR R4, [SP, #4]
	ADDS R2, R2, R4
	BVS arithmetic_overflow
	LDR R4, [SP, #0]
	MUL R2, R2, R4
	LDR R4, [SP, #4]
	SUBS R2, R2, R4
	BVS arithmetic_overflow
	LDR R4, [SP, #0]
	CMP R4, #0
	BEQ div_by_zero
	SDIV R2, R2, R4
	LDR R4, [SP, #4]
	LDR R5, [SP, #0]
	MUL R4, R4, R5
	LDR R5, [SP, #0]
	LDR R6, [SP, #4]
	SUBS R5, R5, R6
	BVS arithmetic_overflow
	ADDS R4, R4, R5
	BVS arithmetic_overflow
	LDR R5, [SP, #0]
	LDR R6, [SP, #0]
	ADDS R5, R5, R6
	BVS arithmetic_overflow
	LDR R6, [SP, #4]
	LDR R7, [SP, #4]
	SUBS R6, R6, R7
	BVS arithmetic_overflow
	SUBS R5, R5, R6
	BVS arithmetic_overflow
	MUL R4, R4, R5
	ADDS R2, R2, R4
	BVS arithmetic_overflow
	STR R2, [SP, #8]
@ Beginning of main instructions:
	LDR R1, =str_0
	MOV R0, #1
	MOV R2, #20
	MOV R7, #4
	SWI #0
	LDR R0, [SP, #8]
	BL print_int
	BL print_newline
	B end_main
error_exit:
@ Generic error handler - cleanup and exit with code 1
	ADD SP, SP, #16
	POP {R4, R5, R6, R7}
	MOV R0, #1
	MOV R7, #1
	SWI #0
div_by_zero:
@ Print division by zero error message
	LDR R0, =error_div_zero_msg
    bl printf
	MOV R0, #0
    bl fflush
	B error_exit
arithmetic_overflow:
@ Print arithmetic overflow error message
	LDR R0, =error_overflow_msg
    bl printf
	MOV R0, #0
    bl fflush
	B error_exit
end_main:
@ Restoring stack pointer
	ADD SP, SP, #16
@ Restoring callee-saved registers (R4-R7)
	POP {R4, R5, R6, R7}
	MOV R0, #0
	MOV R7, #1
	SWI #0
print_int:
@ Call printf with format "%d"
	PUSH {LR}
	MOV R1, R0
	LDR R0, =fmt_int
    bl printf
	MOV R0, #0
    bl fflush
	POP {LR}
	BX LR
print_float:
@ Call printf with format "%.2f" - convert to double and pass in R1:R2
	PUSH {LR}
	VCVT.F64.F32 D0, S0
	VMOV R1, R2, D0
	LDR R0, =fmt_float
    bl printf
	MOV R0, #0
    bl fflush
	POP {LR}
	BX LR
print_newline:
@ Call printf with newline
	PUSH {LR}
	LDR R0, =fmt_newline
    bl printf
	MOV R0, #0
    bl fflush
	POP {LR}
	BX LR
.data
fmt_int:
.asciz "%d"
fmt_float:
.asciz "%.2f"
fmt_newline:
.asciz "\n"
error_div_zero_msg:
.asciz "Error: division by zero\n"
error_overflow_msg:
.asciz "Error: arithmetic overflow\n"
.section .note.GNU-stack,"",%progbits
@ End of ARM Main program
