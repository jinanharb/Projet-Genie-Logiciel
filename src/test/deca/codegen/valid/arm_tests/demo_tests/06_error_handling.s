.data
str_0: .asciz "=== Error Handling Demo ==="
str_1: .asciz "42 / 6 = "
str_2: .asciz "Now attempting division by zero..."
str_3: .asciz "This should NOT appear!"

.text
.global main
main:
@ ARM Main program
	PUSH {R4, R5}
@ Saving callee-saved registers (R4-R5)
	SUB SP, SP, #24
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
@ Beginning of main instructions:
	LDR R1, =str_0
	MOV R0, #1
	MOV R2, #27
	MOV R7, #4
	SWI #0
	BL print_newline
	MOV R4, #42
	STR R4, [SP, #0]
	MOV R4, #6
	STR R4, [SP, #4]
	LDR R4, [SP, #0]
	LDR R5, [SP, #4]
	CMP R5, #0
	BEQ div_by_zero
	SDIV R4, R4, R5
	STR R4, [SP, #8]
	LDR R1, =str_1
	MOV R0, #1
	MOV R2, #9
	MOV R7, #4
	SWI #0
	LDR R0, [SP, #8]
	BL print_int
	BL print_newline
	LDR R1, =str_2
	MOV R0, #1
	MOV R2, #34
	MOV R7, #4
	SWI #0
	BL print_newline
	MOV R4, #10
	STR R4, [SP, #12]
	MOV R4, #0
	STR R4, [SP, #16]
	LDR R4, [SP, #12]
	LDR R5, [SP, #16]
	CMP R5, #0
	BEQ div_by_zero
	SDIV R4, R4, R5
	STR R4, [SP, #20]
	LDR R1, =str_3
	MOV R0, #1
	MOV R2, #23
	MOV R7, #4
	SWI #0
	BL print_newline
	B end_main
error_exit:
@ Generic error handler - cleanup and exit with code 1
	ADD SP, SP, #24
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
end_main:
@ Restoring stack pointer
	ADD SP, SP, #24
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
.section .note.GNU-stack,"",%progbits
@ End of ARM Main program
