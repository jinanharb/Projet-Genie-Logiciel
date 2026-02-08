.data
str_0: .asciz "=== Register Spilling Demo ==="
str_1: .asciz "Sum of 1+2+3+4+5+6+7+8 = "
str_2: .asciz "(1+2)*(3+4) + (5+6)*(7+8) = "

.text
.global main
main:
@ ARM Main program
	PUSH {R4, R5, R6, R7}
@ Saving callee-saved registers (R4-R7)
	SUB SP, SP, #40
@ Start of ARM Main code
@ Declarations of variables:
	MOV R2, #0
	STR R2, [SP, #0]
	MOV R2, #0
	STR R2, [SP, #4]
	MOV R2, #0
	STR R2, [SP, #8]
	MOV R2, #0
	STR R2, [SP, #12]
	MOV R2, #0
	STR R2, [SP, #16]
	MOV R2, #0
	STR R2, [SP, #20]
	MOV R2, #0
	STR R2, [SP, #24]
	MOV R2, #0
	STR R2, [SP, #28]
	MOV R2, #0
	STR R2, [SP, #32]
@ Beginning of main instructions:
	LDR R1, =str_0
	MOV R0, #1
	MOV R2, #30
	MOV R7, #4
	SWI #0
	BL print_newline
	MOV R4, #1
	STR R4, [SP, #0]
	MOV R4, #2
	STR R4, [SP, #4]
	MOV R4, #3
	STR R4, [SP, #8]
	MOV R4, #4
	STR R4, [SP, #12]
	MOV R4, #5
	STR R4, [SP, #16]
	MOV R4, #6
	STR R4, [SP, #20]
	MOV R4, #7
	STR R4, [SP, #24]
	MOV R4, #8
	STR R4, [SP, #28]
	LDR R4, [SP, #0]
	LDR R5, [SP, #4]
	ADDS R4, R4, R5
	BVS arithmetic_overflow
	LDR R5, [SP, #8]
	LDR R6, [SP, #12]
	ADDS R5, R5, R6
	BVS arithmetic_overflow
	ADDS R4, R4, R5
	BVS arithmetic_overflow
	LDR R5, [SP, #16]
	LDR R6, [SP, #20]
	ADDS R5, R5, R6
	BVS arithmetic_overflow
	ADDS R4, R4, R5
	BVS arithmetic_overflow
	LDR R5, [SP, #24]
	LDR R6, [SP, #28]
	ADDS R5, R5, R6
	BVS arithmetic_overflow
	ADDS R4, R4, R5
	BVS arithmetic_overflow
	STR R4, [SP, #32]
	LDR R1, =str_1
	MOV R0, #1
	MOV R2, #25
	MOV R7, #4
	SWI #0
	LDR R0, [SP, #32]
	BL print_int
	BL print_newline
	LDR R4, [SP, #0]
	LDR R5, [SP, #4]
	ADDS R4, R4, R5
	BVS arithmetic_overflow
	LDR R5, [SP, #8]
	LDR R6, [SP, #12]
	ADDS R5, R5, R6
	BVS arithmetic_overflow
	MUL R4, R4, R5
	LDR R5, [SP, #16]
	LDR R6, [SP, #20]
	ADDS R5, R5, R6
	BVS arithmetic_overflow
	LDR R6, [SP, #24]
	LDR R7, [SP, #28]
	ADDS R6, R6, R7
	BVS arithmetic_overflow
	MUL R5, R5, R6
	ADDS R4, R4, R5
	BVS arithmetic_overflow
	STR R4, [SP, #32]
	LDR R1, =str_2
	MOV R0, #1
	MOV R2, #28
	MOV R7, #4
	SWI #0
	LDR R0, [SP, #32]
	BL print_int
	BL print_newline
	B end_main
error_exit:
@ Generic error handler - cleanup and exit with code 1
	ADD SP, SP, #40
	POP {R4, R5, R6, R7}
	MOV R0, #1
	MOV R7, #1
	SWI #0
arithmetic_overflow:
@ Print arithmetic overflow error message
	LDR R0, =error_overflow_msg
    bl printf
	MOV R0, #0
    bl fflush
	B error_exit
end_main:
@ Restoring stack pointer
	ADD SP, SP, #40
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
error_overflow_msg:
.asciz "Error: arithmetic overflow\n"
.section .note.GNU-stack,"",%progbits
@ End of ARM Main program
