.data
str_0: .asciz "10 + 2 = "
str_1: .asciz "10 - 2 = "
str_2: .asciz "10 * 2 = "
str_3: .asciz "10 / 2 = "

.text
.global main
main:
@ ARM Main program
	PUSH {R4}
@ Saving callee-saved registers (R4-R4)
	SUB SP, SP, #28
@ Start of ARM Main code
@ Declarations of variables:
	MOV R2, #10
	STR R2, [SP, #0]
	MOV R2, #2
	STR R2, [SP, #4]
	LDR R2, [SP, #0]
	LDR R4, [SP, #4]
	ADDS R2, R2, R4
	BVS arithmetic_overflow
	STR R2, [SP, #8]
	LDR R2, [SP, #0]
	LDR R4, [SP, #4]
	SUBS R2, R2, R4
	BVS arithmetic_overflow
	STR R2, [SP, #12]
	LDR R2, [SP, #0]
	LDR R4, [SP, #4]
	MUL R2, R2, R4
	STR R2, [SP, #16]
	LDR R2, [SP, #0]
	LDR R4, [SP, #4]
	CMP R4, #0
	BEQ div_by_zero
	SDIV R2, R2, R4
	STR R2, [SP, #20]
@ Beginning of main instructions:
	LDR R1, =str_0
	MOV R0, #1
	MOV R2, #9
	MOV R7, #4
	SWI #0
	LDR R0, [SP, #8]
	BL print_int
	BL print_newline
	LDR R1, =str_1
	MOV R0, #1
	MOV R2, #9
	MOV R7, #4
	SWI #0
	LDR R0, [SP, #12]
	BL print_int
	BL print_newline
	LDR R1, =str_2
	MOV R0, #1
	MOV R2, #9
	MOV R7, #4
	SWI #0
	LDR R0, [SP, #16]
	BL print_int
	BL print_newline
	LDR R1, =str_3
	MOV R0, #1
	MOV R2, #9
	MOV R7, #4
	SWI #0
	LDR R0, [SP, #20]
	BL print_int
	BL print_newline
	B end_main
error_exit:
@ Generic error handler - cleanup and exit with code 1
	ADD SP, SP, #28
	POP {R4}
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
	ADD SP, SP, #28
@ Restoring callee-saved registers (R4-R4)
	POP {R4}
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
