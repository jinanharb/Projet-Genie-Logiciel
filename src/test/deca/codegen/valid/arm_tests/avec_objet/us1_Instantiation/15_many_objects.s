.data
str_0: .asciz "Created 10 nodes"

.extern malloc

.data
.align 2
vtable_Object:
    .word 0
    .word code.Object.equals
vtable_Node:
    .word 0

.text
.global main
main:
@ ARM Main program
	PUSH {R4, R5}
@ Saving callee-saved registers (R4-R5)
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
	MOV R2, #0
	STR R2, [SP, #36]
@ Beginning of main instructions:
	MOV R0, #8
	BL malloc
	MOV R4, R0
	LDR R5, =vtable_Node
	STR R5, [R4, #0]
	MOV R5, #0
	STR R5, [R4, #4]
	STR R4, [SP, #0]
	MOV R0, #8
	BL malloc
	MOV R4, R0
	LDR R5, =vtable_Node
	STR R5, [R4, #0]
	MOV R5, #0
	STR R5, [R4, #4]
	STR R4, [SP, #4]
	MOV R0, #8
	BL malloc
	MOV R4, R0
	LDR R5, =vtable_Node
	STR R5, [R4, #0]
	MOV R5, #0
	STR R5, [R4, #4]
	STR R4, [SP, #8]
	MOV R0, #8
	BL malloc
	MOV R4, R0
	LDR R5, =vtable_Node
	STR R5, [R4, #0]
	MOV R5, #0
	STR R5, [R4, #4]
	STR R4, [SP, #12]
	MOV R0, #8
	BL malloc
	MOV R4, R0
	LDR R5, =vtable_Node
	STR R5, [R4, #0]
	MOV R5, #0
	STR R5, [R4, #4]
	STR R4, [SP, #16]
	MOV R0, #8
	BL malloc
	MOV R4, R0
	LDR R5, =vtable_Node
	STR R5, [R4, #0]
	MOV R5, #0
	STR R5, [R4, #4]
	STR R4, [SP, #20]
	MOV R0, #8
	BL malloc
	MOV R4, R0
	LDR R5, =vtable_Node
	STR R5, [R4, #0]
	MOV R5, #0
	STR R5, [R4, #4]
	STR R4, [SP, #24]
	MOV R0, #8
	BL malloc
	MOV R4, R0
	LDR R5, =vtable_Node
	STR R5, [R4, #0]
	MOV R5, #0
	STR R5, [R4, #4]
	STR R4, [SP, #28]
	MOV R0, #8
	BL malloc
	MOV R4, R0
	LDR R5, =vtable_Node
	STR R5, [R4, #0]
	MOV R5, #0
	STR R5, [R4, #4]
	STR R4, [SP, #32]
	MOV R0, #8
	BL malloc
	MOV R4, R0
	LDR R5, =vtable_Node
	STR R5, [R4, #0]
	MOV R5, #0
	STR R5, [R4, #4]
	STR R4, [SP, #36]
	LDR R1, =str_0
	MOV R0, #1
	MOV R2, #16
	MOV R7, #4
	SWI #0
	BL print_newline
	B end_main
end_main:
@ Restoring stack pointer
	ADD SP, SP, #40
@ Restoring callee-saved registers (R4-R5)
	POP {R4, R5}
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
error_exit:
@ Generic error handler - cleanup and exit with code 1
	ADD SP, SP, #40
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
