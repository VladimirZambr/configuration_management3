INPUT ?= tests/test.yaml
OUTPUT ?= build/test.bin
MODE ?=
.PHONY: build run test clean
build:
	@mkdir -p build
	@javac -encoding UTF-8 -d build src/*.java
run: build
	@java -Dfile.encoding=UTF-8 -cp build Assembler "$(INPUT)" "$(OUTPUT)" $(MODE)
test: build
	@java -Dfile.encoding=UTF-8 -cp build Assembler tests/test.yaml build/test.bin --test > build/test.txt
	@diff -u tests/expected.txt build/test.txt
	@test "$$(od -An -tx1 -v build/test.bin | tr -d '[:space:]')" = '0866010000876a010000bbf410000039dd010000'
	@echo 'Вывод и двоичный файл совпали с образцом'
clean:
	rm -rf build
