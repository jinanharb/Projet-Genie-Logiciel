.data
str_0: .asciz "i6="
str_1: .asciz " f6="

.text
.global main
main:
@ ARM Main program
	PUSH {R4, R5}
@ Saving callee-saved registers (R4-R5)
	SUB SP, SP, #48
@ Start of ARM Main code
@ Declarations of variables:
	MOV R2, #100
	STR R2, [SP, #0]
	LDR R2, =0x42C90000
	VMOV S1, R2
	VSTR.F32 S1, [SP, #4]
	LDR R2, [SP, #0]
	MOV R4, #2
	CMP R4, #0
	BEQ div_by_zero
	SDIV R2, R2, R4
	STR R2, [SP, #8]
	VLDR.F32 S1, [SP, #4]
	LDR R2, =0x40000000
	VMOV S0, R2
	VDIV.F32 S1, S1, S0
	VSTR.F32 S1, [SP, #12]
	LDR R2, [SP, #8]
	MOV R4, #3
	MUL R2, R2, R4
	STR R2, [SP, #16]
	VLDR.F32 S1, [SP, #12]
	LDR R2, =0x40400000
	VMOV S0, R2
	VMUL.F32 S1, S1, S0
	VSTR.F32 S1, [SP, #20]
	LDR R2, [SP, #16]
	LDR R4, [SP, #0]
	SUBS R2, R2, R4
	BVS arithmetic_overflow
	STR R2, [SP, #24]
	VLDR.F32 S1, [SP, #20]
	VLDR.F32 S0, [SP, #4]
	VSUB.F32 S1, S1, S0
	VSTR.F32 S1, [SP, #28]
	LDR R2, [SP, #24]
	LDR R4, [SP, #8]
	ADDS R2, R2, R4
	BVS arithmetic_overflow
	LDR R4, [SP, #16]
	ADDS R2, R2, R4
	BVS arithmetic_overflow
	STR R2, [SP, #32]
	VLDR.F32 S1, [SP, #28]
	VLDR.F32 S0, [SP, #12]
	VADD.F32 S1, S1, S0
	VLDR.F32 S0, [SP, #20]
	VADD.F32 S1, S1, S0
	VSTR.F32 S1, [SP, #36]
	LDR R2, [SP, #0]
	LDR R4, [SP, #8]
	ADDS R2, R2, R4
	BVS arithmetic_overflow
	LDR R4, [SP, #16]
	LDR R5, [SP, #24]
	SUBS R4, R4, R5
	BVS arithmetic_overflow
	MUL R2, R2, R4
	LDR R4, [SP, #32]
	MOV R5, #1
	ADDS R4, R4, R5
	BVS arithmetic_overflow
	CMP R4, #0
	BEQ div_by_zero
	SDIV R2, R2, R4
	STR R2, [SP, #40]
	VLDR.F32 S1, [SP, #4]
	VLDR.F32 S0, [SP, #12]
	VADD.F32 S1, S1, S0
	VLDR.F32 S0, [SP, #20]
	VLDR.F32 S2, [SP, #28]
	VSUB.F32 S0, S0, S2
	VMUL.F32 S1, S1, S0
	VLDR.F32 S0, [SP, #36]
	LDR R2, =0x3F800000
	VMOV S2, R2
	VADD.F32 S0, S0, S2
	VDIV.F32 S1, S1, S0
	VSTR.F32 S1, [SP, #44]
@ Beginning of main instructions:
	LDR R1, =str_0
	MOV R0, #1
	MOV R2, #3
	MOV R7, #4
	SWI #0
	LDR R0, [SP, #40]
	BL print_int
	LDR R1, =str_1
	MOV R0, #1
	MOV R2, #4
	MOV R7, #4
	SWI #0
	VLDR.F32 S0, [SP, #44]
	BL print_float
	BL print_newline
	B end_main
error_exit:
@ Generic error handler - cleanup and exit with code 1
	ADD SP, SP, #48
	POP {R4, R5}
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
	ADD SP, SP, #48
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
error_div_zero_msg:
.asciz "Error: division by zero\n"
error_overflow_msg:
.asciz "Error: arithmetic overflow\n"
.section .note.GNU-stack,"",%progbits
@ End of ARM Main program
