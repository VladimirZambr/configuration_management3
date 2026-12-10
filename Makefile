INPUT ?= tests/test.yaml
OUTPUT ?= build/test.bin
MODE ?=
.PHONY: build run test clean interpret test3 test4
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

PROGRAM ?= build/copy.bin
DUMP ?= build/dump.xml
START ?= 100
END ?= 105

interpret: build
	@java -Dfile.encoding=UTF-8 -cp build Interpreter "$(PROGRAM)" "$(DUMP)" "$(START)" "$(END)"

test3: build
	@$(MAKE) --no-print-directory run INPUT=tests/copy.yaml OUTPUT=build/copy.bin MODE=
	@$(MAKE) --no-print-directory interpret PROGRAM=build/copy.bin DUMP=build/copy.xml START=100 END=105
	@diff -u tests/copy-expected.xml build/copy.xml
	@echo 'Исходный массив и копия совпали с образцом'

test4: build
	@$(MAKE) --no-print-directory run INPUT=tests/test4.yaml OUTPUT=build/test4.bin MODE=
	@$(MAKE) --no-print-directory interpret PROGRAM=build/test4.bin DUMP=build/test4.xml START=110 END=112
	@diff -u tests/test4-expected.xml build/test4.xml
	@echo 'Команда le прошла проверки <, = и >'