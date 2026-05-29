#!/usr/bin/env bash
#
# Compila todas as solucoes e roda os casos de teste de tests/.
# Cada par <classe>:<arquivo>.in e comparado com <arquivo>.expected.
#
set -u

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SRC="$ROOT/src"
OUT="$ROOT/out"
TESTS="$ROOT/tests"

mkdir -p "$OUT"
echo "Compilando..."
javac -d "$OUT" "$SRC"/*.java || { echo "Falha na compilacao"; exit 1; }

# Mapa: prefixo do arquivo de teste -> classe Java
declare -A CLASS=(
  [cube]=ProblemA_RubikCube
  [sentence]=ProblemB_Sentence
  [get]=ProblemC_IndianaJones
  [shop]=ProblemD_DutyFreeShop
  [convex]=ProblemE_NotTooConvexHull
  [spam]=ProblemF_Spam
  [noise]=ProblemG_NoiseEffect
  [market]=ProblemH_Supermarket
)

pass=0
fail=0
for input in "$TESTS"/*.in; do
  name="$(basename "$input" .in)"          # ex.: cube_sample
  prefix="${name%%_*}"                      # ex.: cube
  expected="$TESTS/$name.expected"
  cls="${CLASS[$prefix]:-}"
  if [[ -z "$cls" || ! -f "$expected" ]]; then
    continue
  fi
  got="$(java -cp "$OUT" "$cls" < "$input")"
  if diff <(printf '%s' "$got") <(cat "$expected") >/dev/null 2>&1 \
     || [[ "$got" == "$(cat "$expected")" ]]; then
    echo "OK   $name ($cls)"
    pass=$((pass+1))
  else
    echo "FALHA $name ($cls)"
    echo "--- esperado ---"; cat "$expected"
    echo "--- obtido ---";   printf '%s\n' "$got"
    fail=$((fail+1))
  fi
done

echo
echo "Resultado: $pass OK, $fail FALHA"
[[ $fail -eq 0 ]]
