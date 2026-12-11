(ns aoc.day11,
  (:require
   [clojure.string :as str]
   [clojure.test :refer [deftest is]]))

(def ops {"+" + "-" - "<" < ">" >})

(defn do-op [op acc a b]
  ((ops op) (if (= "acc" a) acc (parse-long a)) (if (= "acc" b) acc (parse-long b))))

(defn parse-line [line]
  (re-matches #"acc = (acc|-?\d+) ([+-]) (acc|-?\d+)(?: if acc ([<>]) (-?\d+))?" line))

(defn part1 [input]
  (reduce
   (fn [acc, line]
     (let [[_ a op b cmp y] (parse-line line) result (do-op op acc a b)]
       (if (nil? cmp)
         result
         (if ((ops cmp) acc (parse-long y)) result acc))))
   2026
   (-> input str/trimr str/split-lines)))

(defn overlap [[start1 end1 :as r1] [start2 end2 :as r2]]
  (when (and r1 r2)
    (let [[start end] [(max start1 start2) (min end1 end2)]]
      (when (<= start end) [start end]))))

(defn get-ranges [[_ _ _ _ cmp y]]
  (let [y (some-> y parse-long)]
    (cond
      (nil? cmp) [[Long/MIN_VALUE Long/MAX_VALUE] nil]
      (= cmp ">") [[(inc y) Long/MAX_VALUE] [Long/MIN_VALUE y]]
      (= cmp "<") [[Long/MIN_VALUE (dec y)] [y Long/MAX_VALUE]])))

(defn undo [[start end] [_ a op b _ _]]
  (cond
    (= op "+") [(- start (parse-long b)) (- end (parse-long b))]
    (= op "-") [(- (parse-long a) end) (- (parse-long a) start)]))

(defn step [current-range line]
  (let [[match-range skip-range] (get-ranges line)]
    (remove nil?
            [(overlap (undo current-range line) match-range)
             (overlap current-range skip-range)])))

(defn merge-ranges [ranges]
  (reduce
   (fn [acc [start end]]
     (if-let [[prev-start prev-end] (peek acc)]
       (if (<= start (inc prev-end))
         (conj (pop acc) [prev-start end])
         (conj acc [start end]))
       (conj acc [start end])))
   []
   (sort-by first ranges)))

(defn part2 [input]
  (->> input
       str/trimr
       str/split-lines
       reverse
       (map parse-line)
       (reduce (fn [acc, line] (merge-ranges (mapcat #(step % line) acc))) [[2026 2026]])
       (map (fn [[start end]] (inc (- end start))))
       (reduce +)))

(def sample "acc = acc + 48 if acc < 460
acc = 1538 - acc
acc = 2109 - acc if acc > 1055
acc = acc + 513
acc = acc + -8 if acc > 1554
acc = 3937 - acc
acc = 4773 - acc if acc > 2385
acc = acc + 1 if acc > 2380
acc = 4765 - acc if acc < 2382
acc = acc + -1 if acc < 2384
acc = 4769 - acc if acc < 2385
acc = acc + -359
")

(deftest part1-test
  (is (= 3545 (part1 sample))))

(deftest part2-test
  (is (= 40 (part2 sample))))