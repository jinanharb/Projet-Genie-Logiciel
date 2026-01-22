.data

.text
.global main
main:
@ ARM Main program
	PUSH {R4, R5}
@ Saving callee-saved registers (R4-R5)
	SUB SP, SP, #16
@ Start of ARM Main code
@ Declarations of variables:
	MOV R2, #0
	STR R2, [SP, #0]
	MOV R2, #0
	STR R2, [SP, #4]
	MOV R2, #0
	STR R2, [SP, #8]
@ Beginning of main instructions:
while_start_0:
	LDR R0, [SP, #0]
	MOV R4, R0
	MOV R0, #5
	CMP R4, R0
	MOVLT R0, #1
	MOVGE R0, #0
	CMP R0, #0
	BEQ while_end_0
	LDR R0, [SP, #0]
	MOV R4, R0
	MOV R0, #0
	CMP R4, R0
	MOVEQ R0, #1
	MOVNE R0, #0
	CMP R0, #0
	BEQ if_else_1
	LDR R4, [SP, #4]
	MOV R5, #1
	ADDS R4, R4, R5
	BVS arithmetic_overflow
	STR R4, [SP, #4]
	B if_end_1
if_else_1:
	LDR R0, [SP, #0]
	MOV R4, R0
	MOV R0, #2
	CMP R4, R0
	MOVEQ R0, #1
	MOVNE R0, #0
	CMP R0, #0
	BEQ if_else_2
	LDR R4, [SP, #4]
	MOV R5, #1
	ADDS R4, R4, R5
	BVS arithmetic_overflow
	STR R4, [SP, #4]
	B if_end_2
if_else_2:
	LDR R0, [SP, #0]
	MOV R4, R0
	MOV R0, #4
	CMP R4, R0
	MOVEQ R0, #1
	MOVNE R0, #0
	CMP R0, #0
	BEQ if_else_3
	LDR R4, [SP, #4]
	MOV R5, #1
	ADDS R4, R4, R5
	BVS arithmetic_overflow
	STR R4, [SP, #4]
	B if_end_3
if_else_3:
	LDR R4, [SP, #8]
	MOV R5, #1
	ADDS R4, R4, R5
	BVS arithmetic_overflow
	STR R4, [SP, #8]
if_end_3:
if_end_2:
if_end_1:
	LDR R4, [SP, #0]
	MOV R5, #1
	ADDS R4, R4, R5
	BVS arithmetic_overflow
	STR R4, [SP, #0]
	B while_start_0
while_end_0:
	LDR R0, [SP, #4]
	BL print_int
	BL print_newline
	LDR R0, [SP, #8]
	BL print_int
	BL print_newline
	B end_main
error_exit:
@ Generic error handler - cleanup and exit with code 1
	ADD SP, SP, #16
	POP {R4, R5}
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
	ADD SP, SP, #16
@ Restoring callee-saved registers (R4-R5)
	POP {R4, R5}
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
