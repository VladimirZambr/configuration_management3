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
	@diff -u tests/expected/expected.txt build/test.txt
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
	@diff -u tests/expected/copy-expected.xml build/copy.xml
	@echo 'Исходный массив и копия совпали с образцом'

test4: build
	@$(MAKE) --no-print-directory run INPUT=tests/test4.yaml OUTPUT=build/test4.bin MODE=
	@$(MAKE) --no-print-directory interpret PROGRAM=build/test4.bin DUMP=build/test4.xml START=110 END=112
	@diff -u tests/expected/test4-expected.xml build/test4.xml
	@echo 'Команда le прошла проверки <, = и >'


vector-test1: build
	@$(MAKE) --no-print-directory run INPUT=tests/vector1.yaml OUTPUT=build/vector1.bin MODE=
	@$(MAKE) --no-print-directory interpret PROGRAM=build/vector1.bin DUMP=build/vector1.xml START=100 END=107
	@diff -u tests/expected/vector1-expected.xml build/vector1.xml
	@echo "Вектор совпал с образцом"

vector-test2: build
	@$(MAKE) --no-print-directory run INPUT=tests/vector2.yaml OUTPUT=build/vector2.bin MODE=
	@$(MAKE) --no-print-directory interpret PROGRAM=build/vector2.bin DUMP=build/vector2.xml START=100 END=107
	@diff -u tests/expected/vector2-expected.xml build/vector2.xml
	@echo "Вектор совпал с образцом"

vector-test3: build
	@$(MAKE) --no-print-directory run INPUT=tests/vector3.yaml OUTPUT=build/vector3.bin MODE=
	@$(MAKE) --no-print-directory interpret PROGRAM=build/vector3.bin DUMP=build/vector3.xml START=100 END=107
	@diff -u tests/expected/vector3-expected.xml build/vector3.xml
	@echo "Вектор совпал с образцом"


test5: build
	@$(MAKE) --no-print-directory vector-test1
	@$(MAKE) --no-print-directory vector-test2
	@$(MAKE) --no-print-directory vector-test3