.data
str_0: .asciz "a = "
str_1: .asciz "b = "
str_2: .asciz "c = "

.text
.global main
main:
@ ARM Main program
	SUB SP, SP, #16
@ Start of ARM Main code
@ Declarations of variables:
	LDR R2, =0x3FC00000
	VMOV S1, R2
	VSTR.F32 S1, [SP, #0]
	LDR R2, =0x40200000
	VMOV S1, R2
	VSTR.F32 S1, [SP, #4]
	LDR R2, =0x40600000
	VMOV S1, R2
	VSTR.F32 S1, [SP, #8]
@ Beginning of main instructions:
	LDR R1, =str_0
	MOV R0, #1
	MOV R2, #4
	MOV R7, #4
	SWI #0
	VLDR.F32 S0, [SP, #0]
	BL print_float
	BL print_newline
	LDR R1, =str_1
	MOV R0, #1
	MOV R2, #4
	MOV R7, #4
	SWI #0
	VLDR.F32 S0, [SP, #4]
	BL print_float
	BL print_newline
	LDR R1, =str_2
	MOV R0, #1
	MOV R2, #4
	MOV R7, #4
	SWI #0
	VLDR.F32 S0, [SP, #8]
	BL print_float
	BL print_newline
	B end_main
error_exit:
@ Generic error handler - cleanup and exit with code 1
	ADD SP, SP, #16
	MOV R0, #1
	MOV R7, #1
	SWI #0
end_main:
@ Restoring stack pointer
	ADD SP, SP, #16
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
