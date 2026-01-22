.data

.text
.global main
main:
@ ARM Main program
	PUSH {R4}
@ Saving callee-saved registers (R4-R4)
	SUB SP, SP, #20
@ Start of ARM Main code
@ Declarations of variables:
	MOV R2, #15
	STR R2, [SP, #0]
	MOV R2, #10
	STR R2, [SP, #4]
	MOV R2, #20
	STR R2, [SP, #8]
	MOV R2, #0
	STR R2, [SP, #12]
@ Beginning of main instructions:
	LDR R0, [SP, #0]
	MOV R4, R0
	LDR R0, [SP, #4]
	CMP R4, R0
	MOVGT R0, #1
	MOVLE R0, #0
	CMP R0, #0
	BEQ and_false_0
	LDR R0, [SP, #8]
	MOV R4, R0
	LDR R0, [SP, #0]
	CMP R4, R0
	MOVGT R0, #1
	MOVLE R0, #0
	B and_end_0
and_false_0:
	MOV R0, #0
and_end_0:
	CMP R0, #0
	BEQ if_else_1
	MOV R4, #1
	STR R4, [SP, #12]
	B if_end_1
if_else_1:
	MOV R4, #0
	STR R4, [SP, #12]
if_end_1:
	LDR R0, [SP, #12]
	BL print_int
	BL print_newline
	B end_main
error_exit:
@ Generic error handler - cleanup and exit with code 1
	ADD SP, SP, #20
	POP {R4}
	MOV R0, #1
	MOV R7, #1
	SWI #0
end_main:
@ Restoring stack pointer
	ADD SP, SP, #20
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
.section .note.GNU-stack,"",%progbits
@ End of ARM Main program
