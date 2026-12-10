(ns aoc.day10,
  (:require
   [clojure.test :refer [deftest is]]
   [aoc.grid :as grid]
   [clojure.string :as str]))

(defn passable? [grid node] (#{\. \@ \S} ((:cells grid) node)))

(defn serial-neighbors [grid node]
  (set
   (for [neighbor (grid/neighbors node) :when (passable? grid neighbor)] neighbor)))

(defn broadcast-neighbors [grid robots]
  (for [dir (keys grid/offsets)]
    (vec
     (for [robot robots
           :let [try-step (grid/move robot dir)]]
       (if (passable? grid try-step) try-step robot)))))

(defn bfs
  ([start neighbors-fn] (bfs start neighbors-fn (constantly false)))
  ([start neighbors-fn goal?]
   (loop [q #{start}
          dist-map {start 0}
          dist 0]
     (cond
       (some goal? q) dist-map
       (empty? q) dist-map
       :else (let [next-dist (inc dist)
                   q' (set (for [node q neighbor (neighbors-fn node)
                                 :when (not (contains? dist-map neighbor))]
                             neighbor))]
               (recur q' (into dist-map (zipmap q' (repeat next-dist))) next-dist))))))

(defn to-shelter-costs
  ([grid neighbors-fn] (to-shelter-costs grid neighbors-fn (constantly false)))
  ([grid neighbors-fn goal?]
   (let [robots (grid/coords-of grid \@)
         shelters (grid/coords-of grid \S)]
     (vec (for [robot robots :let [cost-map (bfs robot neighbors-fn goal?)]]
            (vec (for [shelter shelters]
                   (get cost-map shelter ##Inf))))))))

(def cheapter-shelter-cost
  (memoize
   (fn
     ([cost-matrix] (cheapter-shelter-cost cost-matrix #{}))
     ([cost-matrix taken]
      (let [next-robot (count taken)
            shelter-count (count (first cost-matrix))]
        (if (= next-robot (count cost-matrix))
          0
          (apply min
                 ##Inf
                 (for [idx (range shelter-count)
                       :when (not (contains? taken idx))
                       :let [cost-candidate (get-in cost-matrix [next-robot idx])]]
                   (+ cost-candidate (cheapter-shelter-cost cost-matrix (conj taken idx)))))))))))

(defn part1 [input]
  (let [grids (map #(grid/parse-grid %) (str/split input #"\n\n"))]
    (reduce *
            (map
             #(->
               %
               (to-shelter-costs (partial serial-neighbors %))
               cheapter-shelter-cost)
             grids))))

(defn shelter-dist-table [grid]
  (apply merge (map #(bfs % (partial serial-neighbors grid)) (grid/coords-of grid \S))))

(defn heuristic [table robots] (apply max (map #(table %) robots)))

(defn a-star
  [start neighbors-fn goal? h]
  (loop [open (sorted-set [(h start) 0 start])
         best {start 0}]
    (when-let [[_ steps node :as entry] (first open)]
      (if (goal? node)
        steps
        (let [open' (disj open entry)
              neighbors (neighbors-fn node)
              [open best] (reduce
                           (fn [[open best] neighbor]
                             (if (< (inc steps) (get best neighbor ##Inf))
                               [(conj open [(+ steps 1 (h neighbor)) (inc steps) neighbor])
                                (assoc best neighbor (inc steps))]
                               [open best]))
                           [open' best]
                           neighbors)]
          (recur open best))))))

(defn part2 [input]
  (let [grids (map #(grid/parse-grid %) (str/split input #"\n\n"))]
    (reduce
     *
     (for [g grids]
       (let [robots (vec (grid/coords-of g \@))
             shelters (grid/coords-of g \S)
             h-table (shelter-dist-table g)
             goal? (fn [robot-locs] (every? shelters robot-locs))]
         (a-star
          robots
          (partial broadcast-neighbors g)
          goal?
          (partial heuristic h-table)))))))

(def sample "###################
#@#...#@....#@....#
#.#.#.#.###.#.#####
#...#.#.#.#.#.#...#
#.#####.#.#.#.#.#.#
#....S#...#S#...#S#
###################

#########################
#@..#.#@....#@..#.#@....#
#.###.#.#####.#.#.#####.#
#.....#.#...#.#.#.#.#...#
#####.#.#.###.###.#.#.###
#....S#....S#....S#....S#
#########################

#########################
#@..#...#@....#.#@......#
#.#.#.#.#.#####.#.#.#####
#.#...#.#.#.....#.#.....#
#.#######.#.###.#.#####.#
#...#...#.#...#.#.#...#.#
#.#.#.###.###.#.#.###.#.#
#.#....S#.....#S#...#..S#
#########################
")

(deftest part1-test
  (is (= 48384 (part1 sample))))

(deftest part2-test
  (is (= (* 21 16 34) (part2 sample))))


