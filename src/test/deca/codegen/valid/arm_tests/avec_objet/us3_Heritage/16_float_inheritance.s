.data

.extern malloc

.data
.align 2
vtable_Object:
    .word 0
    .word code.Object.equals
vtable_FloatMath:
    .word 0
    .word code.FloatMath.multiply
vtable_AdvancedFloatMath:
    .word vtable_FloatMath
    .word code.FloatMath.multiply
    .word code.AdvancedFloatMath.square

.text
.global main
main:
@ ARM Main program
	PUSH {R4, R5, R6, R7, R8}
@ Saving callee-saved registers (R4-R8)
	SUB SP, SP, #4
@ Start of ARM Main code
@ Declarations of variables:
	MOV R0, #4
	BL malloc
	MOV R2, R0
	LDR R4, =vtable_AdvancedFloatMath
	STR R4, [R2, #0]
	MOV R4, #0
	STR R2, [SP, #0]
@ Beginning of main instructions:
	LDR R4, [SP, #0]
	LDR R2, =0x40200000
	VMOV S0, R2
	VMOV R5, S0
	LDR R2, =0x40800000
	VMOV S0, R2
	VMOV R6, S0
	PUSH {R1, R2, R3}
	MOV R0, R4
	MOV R1, R5
	MOV R2, R6
	LDR R4, [R0, #0]
	LDR R4, [R4, #4]
	BLX R4
	POP {R1, R2, R3}
	VMOV S0, R0
	BL print_float
	BL print_newline
	LDR R7, [SP, #0]
	LDR R2, =0x40400000
	VMOV S0, R2
	VMOV R8, S0
	PUSH {R1, R2, R3}
	MOV R0, R7
	MOV R1, R8
	LDR R4, [R0, #0]
	LDR R4, [R4, #8]
	BLX R4
	POP {R1, R2, R3}
	VMOV S0, R0
	BL print_float
	BL print_newline
	B end_main
error_exit:
@ Generic error handler - cleanup and exit with code 1
	ADD SP, SP, #4
	POP {R4, R5, R6, R7, R8}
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
	ADD SP, SP, #4
@ Restoring callee-saved registers (R4-R8)
	POP {R4, R5, R6, R7, R8}
	MOV R0, #0
	MOV R7, #1
	SWI #0
code.Object.equals:
@ Object.equals implementation - default reference equality
@ Parameters: this=R0 (implicit), other=R1
@ Returns: 1 if equal, 0 if not equal (in R0)
	CMP R0, R1
	MOVEQ R0, #1
	MOVNE R0, #0
	BX LR

@ Class method implementations
code.FloatMath.multiply:
	PUSH {R4, R5, R6, R7, R8, R9, R10, R11, LR}
	SUB SP, SP, #16
	STR R0, [SP, #0]
	STR R1, [SP, #4]
	STR R2, [SP, #8]
	LDR R0, [SP, #4]
	LDR R9, [SP, #8]
	MUL R0, R0, R9
	ADD SP, SP, #16
	POP {R4, R5, R6, R7, R8, R9, R10, R11, PC}
code.AdvancedFloatMath.square:
	PUSH {R4, R5, R6, R7, R8, R9, R10, R11, LR}
	SUB SP, SP, #16
	STR R0, [SP, #0]
	STR R1, [SP, #4]
	MOV R2, #0
	VMOV S1, R2
	VSTR.F32 S1, [SP, #8]
	LDR R10, [SP, #0]
	VLDR.F32 S0, [SP, #4]
	VMOV R11, S0
	VLDR.F32 S0, [SP, #4]
	VMOV R2, S0
	PUSH {R1, R2, R3}
	MOV R0, R10
	MOV R1, R11
	LDR R4, [R0, #0]
	LDR R4, [R4, #4]
	BLX R4
	POP {R1, R2, R3}
	MOV R9, R0
	STR R9, [SP, #8]
	LDR R0, [SP, #8]
	ADD SP, SP, #16
	POP {R4, R5, R6, R7, R8, R9, R10, R11, PC}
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
