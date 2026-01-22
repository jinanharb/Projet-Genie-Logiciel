.data

.text
.global main
main:
@ ARM Main program
	PUSH {R4}
@ Saving callee-saved registers (R4-R4)
	SUB SP, SP, #12
@ Start of ARM Main code
@ Declarations of variables:
	LDR R2, =0x40600000
	VMOV S1, R2
	VSTR.F32 S1, [SP, #0]
	LDR R2, =0x40200000
	VMOV S1, R2
	VSTR.F32 S1, [SP, #4]
	MOV R2, #0
	STR R2, [SP, #8]
@ Beginning of main instructions:
	VLDR.F32 S0, [SP, #0]
	VMOV S2, S0
	VLDR.F32 S0, [SP, #4]
	VMOV S1, S2
	VCMP.F32 S1, S0
	VMRS APSR_nzcv, FPSCR
	MOVGT R0, #1
	MOVLE R0, #0
	CMP R0, #0
	BEQ if_else_0
	MOV R4, #1
	STR R4, [SP, #8]
	B if_end_0
if_else_0:
	MOV R4, #0
	STR R4, [SP, #8]
if_end_0:
	LDR R0, [SP, #8]
	BL print_int
	BL print_newline
	B end_main
error_exit:
@ Generic error handler - cleanup and exit with code 1
	ADD SP, SP, #12
	POP {R4}
	MOV R0, #1
	MOV R7, #1
	SWI #0
end_main:
@ Restoring stack pointer
	ADD SP, SP, #12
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
