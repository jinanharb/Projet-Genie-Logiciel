.data
str_0: .asciz "sum_i="
str_1: .asciz " sum_f="

.text
.global main
main:
@ ARM Main program
	PUSH {R4}
@ Saving callee-saved registers (R4-R4)
	SUB SP, SP, #52
@ Start of ARM Main code
@ Declarations of variables:
	MOV R2, #1
	STR R2, [SP, #0]
	LDR R2, =0x3FC00000
	VMOV S1, R2
	VSTR.F32 S1, [SP, #4]
	MOV R2, #2
	STR R2, [SP, #8]
	LDR R2, =0x40200000
	VMOV S1, R2
	VSTR.F32 S1, [SP, #12]
	MOV R2, #3
	STR R2, [SP, #16]
	LDR R2, =0x40600000
	VMOV S1, R2
	VSTR.F32 S1, [SP, #20]
	MOV R2, #4
	STR R2, [SP, #24]
	LDR R2, =0x40900000
	VMOV S1, R2
	VSTR.F32 S1, [SP, #28]
	MOV R2, #5
	STR R2, [SP, #32]
	LDR R2, =0x40B00000
	VMOV S1, R2
	VSTR.F32 S1, [SP, #36]
	LDR R2, [SP, #0]
	LDR R4, [SP, #8]
	ADDS R2, R2, R4
	BVS arithmetic_overflow
	LDR R4, [SP, #16]
	ADDS R2, R2, R4
	BVS arithmetic_overflow
	LDR R4, [SP, #24]
	ADDS R2, R2, R4
	BVS arithmetic_overflow
	LDR R4, [SP, #32]
	ADDS R2, R2, R4
	BVS arithmetic_overflow
	STR R2, [SP, #40]
	VLDR.F32 S1, [SP, #4]
	VLDR.F32 S0, [SP, #12]
	VADD.F32 S1, S1, S0
	VLDR.F32 S0, [SP, #20]
	VADD.F32 S1, S1, S0
	VLDR.F32 S0, [SP, #28]
	VADD.F32 S1, S1, S0
	VLDR.F32 S0, [SP, #36]
	VADD.F32 S1, S1, S0
	VSTR.F32 S1, [SP, #44]
@ Beginning of main instructions:
	LDR R1, =str_0
	MOV R0, #1
	MOV R2, #6
	MOV R7, #4
	SWI #0
	LDR R0, [SP, #40]
	BL print_int
	LDR R1, =str_1
	MOV R0, #1
	MOV R2, #7
	MOV R7, #4
	SWI #0
	VLDR.F32 S0, [SP, #44]
	BL print_float
	BL print_newline
	B end_main
error_exit:
@ Generic error handler - cleanup and exit with code 1
	ADD SP, SP, #52
	POP {R4}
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
	ADD SP, SP, #52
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
error_overflow_msg:
.asciz "Error: arithmetic overflow\n"
.section .note.GNU-stack,"",%progbits
@ End of ARM Main program
