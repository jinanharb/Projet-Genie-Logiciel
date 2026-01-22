.data
str_0: .asciz "A"
str_1: .asciz "B"
str_2: .asciz "C"
str_3: .asciz "D"

.extern malloc

.data
.align 2
vtable_Object:
    .word 0
    .word code.Object.equals
vtable_A:
    .word 0
    .word code.A.display
vtable_B:
    .word vtable_A
    .word code.B.display
vtable_C:
    .word vtable_B
    .word code.C.display
vtable_D:
    .word vtable_C
    .word code.D.display

.text
.global main
main:
@ ARM Main program
	PUSH {R4, R5, R6, R7}
@ Saving callee-saved registers (R4-R7)
	SUB SP, SP, #16
@ Start of ARM Main code
@ Declarations of variables:
	MOV R0, #4
	BL malloc
	MOV R2, R0
	LDR R4, =vtable_A
	STR R4, [R2, #0]
	MOV R4, #0
	STR R2, [SP, #0]
	MOV R0, #4
	BL malloc
	MOV R2, R0
	LDR R4, =vtable_B
	STR R4, [R2, #0]
	MOV R4, #0
	STR R2, [SP, #4]
	MOV R0, #4
	BL malloc
	MOV R2, R0
	LDR R4, =vtable_C
	STR R4, [R2, #0]
	MOV R4, #0
	STR R2, [SP, #8]
	MOV R0, #4
	BL malloc
	MOV R2, R0
	LDR R4, =vtable_D
	STR R4, [R2, #0]
	MOV R4, #0
	STR R2, [SP, #12]
@ Beginning of main instructions:
	LDR R4, [SP, #0]
	PUSH {R1, R2, R3}
	MOV R0, R4
	LDR R4, [R0, #0]
	LDR R4, [R4, #4]
	BLX R4
	POP {R1, R2, R3}
	LDR R5, [SP, #4]
	PUSH {R1, R2, R3}
	MOV R0, R5
	LDR R4, [R0, #0]
	LDR R4, [R4, #4]
	BLX R4
	POP {R1, R2, R3}
	LDR R6, [SP, #8]
	PUSH {R1, R2, R3}
	MOV R0, R6
	LDR R4, [R0, #0]
	LDR R4, [R4, #4]
	BLX R4
	POP {R1, R2, R3}
	LDR R7, [SP, #12]
	PUSH {R1, R2, R3}
	MOV R0, R7
	LDR R4, [R0, #0]
	LDR R4, [R4, #4]
	BLX R4
	POP {R1, R2, R3}
	B end_main
error_exit:
@ Generic error handler - cleanup and exit with code 1
	ADD SP, SP, #16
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
	ADD SP, SP, #16
@ Restoring callee-saved registers (R4-R7)
	POP {R4, R5, R6, R7}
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
code.A.display:
	PUSH {R4, R5, R6, R7, R8, R9, R10, R11, LR}
	SUB SP, SP, #8
	STR R0, [SP, #0]
	LDR R1, =str_0
	MOV R0, #1
	MOV R2, #1
	MOV R7, #4
	SWI #0
	BL print_newline
	ADD SP, SP, #8
	POP {R4, R5, R6, R7, R8, R9, R10, R11, PC}
code.B.display:
	PUSH {R4, R5, R6, R7, R8, R9, R10, R11, LR}
	SUB SP, SP, #8
	STR R0, [SP, #0]
	LDR R1, =str_1
	MOV R0, #1
	MOV R2, #1
	MOV R7, #4
	SWI #0
	BL print_newline
	ADD SP, SP, #8
	POP {R4, R5, R6, R7, R8, R9, R10, R11, PC}
code.C.display:
	PUSH {R4, R5, R6, R7, R8, R9, R10, R11, LR}
	SUB SP, SP, #8
	STR R0, [SP, #0]
	LDR R1, =str_2
	MOV R0, #1
	MOV R2, #1
	MOV R7, #4
	SWI #0
	BL print_newline
	ADD SP, SP, #8
	POP {R4, R5, R6, R7, R8, R9, R10, R11, PC}
code.D.display:
	PUSH {R4, R5, R6, R7, R8, R9, R10, R11, LR}
	SUB SP, SP, #8
	STR R0, [SP, #0]
	LDR R1, =str_3
	MOV R0, #1
	MOV R2, #1
	MOV R7, #4
	SWI #0
	BL print_newline
	ADD SP, SP, #8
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
