INPUT ?= tests/spec.yaml
OUTPUT ?= build/program.bin
MODE ?=

.PHONY: build run test clean
build: build/Assembler.class

build/Assembler.class: src/Assembler.java
	mkdir -p build
	javac -encoding UTF-8 -d build src/Assembler.java

run: build
	@java -cp build Assembler "$(INPUT)" "$(OUTPUT)" $(MODE)

test: build
	@java -cp build Assembler tests/test.yaml build/test.bin --test > build/test.txt
	@diff -u tests/expected.txt build/test.txt
	@echo 'Команды совпали с образцом'

clean:
	rm -rf build
