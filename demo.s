.data
str_0: .asciz "=== ARM Backend Demo ==="
str_1: .asciz ""
str_2: .asciz "1. Procedural: Loops & Variables"
str_3: .asciz "  Iteration: "
str_4: .asciz ""
str_5: .asciz "2. Object-Oriented: Inheritance"
str_6: .asciz ""
str_7: .asciz "=== Demo Complete! ==="
str_8: .asciz "Point class"
str_9: .asciz "ColorPoint class"

.extern malloc

.data
.align 2
vtable_Object:
    .word 0
    .word code.Object.equals
vtable_Point:
    .word 0
    .word code.Point.getX
    .word code.Point.display
vtable_ColorPoint:
    .word vtable_Point
    .word code.Point.getX
    .word code.ColorPoint.display

.text
.global main
main:
@ ARM Main program
	PUSH {R4, R5, R6}
@ Saving callee-saved registers (R4-R6)
	SUB SP, SP, #12
@ Start of ARM Main code
@ Declarations of variables:
	MOV R2, #0
	STR R2, [SP, #0]
	MOV R2, #0
	STR R2, [SP, #4]
	MOV R2, #0
	STR R2, [SP, #8]
@ Beginning of main instructions:
	LDR R1, =str_0
	MOV R0, #1
	MOV R2, #24
	MOV R7, #4
	SWI #0
	BL print_newline
	LDR R1, =str_1
	MOV R0, #1
	MOV R2, #0
	MOV R7, #4
	SWI #0
	BL print_newline
	LDR R1, =str_2
	MOV R0, #1
	MOV R2, #32
	MOV R7, #4
	SWI #0
	BL print_newline
	MOV R4, #0
	STR R4, [SP, #0]
while_start_0:
	LDR R0, [SP, #0]
	MOV R4, R0
	MOV R0, #3
	CMP R4, R0
	MOVLT R0, #1
	MOVGE R0, #0
	CMP R0, #0
	BEQ while_end_0
	LDR R1, =str_3
	MOV R0, #1
	MOV R2, #13
	MOV R7, #4
	SWI #0
	LDR R0, [SP, #0]
	BL print_int
	BL print_newline
	LDR R4, [SP, #0]
	MOV R5, #1
	ADDS R4, R4, R5
	BVS arithmetic_overflow
	STR R4, [SP, #0]
	B while_start_0
while_end_0:
	LDR R1, =str_4
	MOV R0, #1
	MOV R2, #0
	MOV R7, #4
	SWI #0
	BL print_newline
	LDR R1, =str_5
	MOV R0, #1
	MOV R2, #31
	MOV R7, #4
	SWI #0
	BL print_newline
	MOV R0, #4
	BL malloc
	MOV R4, R0
	LDR R5, =vtable_Point
	STR R5, [R4, #0]
	MOV R5, #0
	STR R4, [SP, #4]
	LDR R4, [SP, #4]
	PUSH {R1, R2, R3}
	MOV R0, R4
	LDR R4, [R0, #0]
	LDR R4, [R4, #8]
	BLX R4
	POP {R1, R2, R3}
	MOV R0, #4
	BL malloc
	MOV R5, R0
	LDR R6, =vtable_ColorPoint
	STR R6, [R5, #0]
	MOV R6, #0
	STR R5, [SP, #8]
	LDR R5, [SP, #8]
	PUSH {R1, R2, R3}
	MOV R0, R5
	LDR R4, [R0, #0]
	LDR R4, [R4, #8]
	BLX R4
	POP {R1, R2, R3}
	LDR R1, =str_6
	MOV R0, #1
	MOV R2, #0
	MOV R7, #4
	SWI #0
	BL print_newline
	LDR R1, =str_7
	MOV R0, #1
	MOV R2, #22
	MOV R7, #4
	SWI #0
	BL print_newline
	B end_main
error_exit:
@ Generic error handler - cleanup and exit with code 1
	ADD SP, SP, #12
	POP {R4, R5, R6}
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
	ADD SP, SP, #12
@ Restoring callee-saved registers (R4-R6)
	POP {R4, R5, R6}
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
code.Point.getX:
	PUSH {R4, R5, R6, R7, R8, R9, R10, R11, LR}
	SUB SP, SP, #8
	STR R0, [SP, #0]
	MOV R0, #10
	ADD SP, SP, #8
	POP {R4, R5, R6, R7, R8, R9, R10, R11, PC}
code.Point.display:
	PUSH {R4, R5, R6, R7, R8, R9, R10, R11, LR}
	SUB SP, SP, #8
	STR R0, [SP, #0]
	LDR R1, =str_8
	MOV R0, #1
	MOV R2, #11
	MOV R7, #4
	SWI #0
	BL print_newline
	ADD SP, SP, #8
	POP {R4, R5, R6, R7, R8, R9, R10, R11, PC}
code.ColorPoint.display:
	PUSH {R4, R5, R6, R7, R8, R9, R10, R11, LR}
	SUB SP, SP, #8
	STR R0, [SP, #0]
	LDR R1, =str_9
	MOV R0, #1
	MOV R2, #16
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
