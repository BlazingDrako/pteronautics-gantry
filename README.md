# Pteronautics Gantry

Rocket design and flight simulation in the browser. Draw a rocket part by part in a technical wireframe
workspace, check its stability as you go, then fly it.

By Andrew Aguiar. Part of the [Pteronautics](https://blazingdrako.github.io/pteronautics/) family.

## What it does

- **Design:** stages, strap-on boosters, pods, nose cones, tubes, transitions, four kinds of fins, internal
  structure, recovery gear and launch guides, nested as deep as the design needs. Side, top, section, 3D and
  fin outline views, live dimensions, and parts you can drag or type exact sizes for (`3 1/2`, `12mm`).
- **Simulation:** 1,500 motors, launch conditions, a launch scene, plots of any flight variable, and safety
  checks for stability, rail exit speed, thrust to weight and landing speed.
- **Files:** opens and saves OpenRocket's `.ork` format. Designs stay in your browser; nothing is uploaded.

Results are estimates. Check a real rocket against your club's safety rules before you fly it.

## Run it

- **macOS:** double-click `start.command` (first time: right-click, then Open).
- **Any system:** `python3 serve.py`, then open http://localhost:8790

You need Python 3 and an internet connection, because the page loads its Java runtime from the web. The folder
also works as it is on a static host such as GitHub Pages. It is made for a laptop or desktop screen.

## How it works

The flight model is [OpenRocket](https://openrocket.info)'s own Java engine, unmodified, running inside the
page on CheerpJ. `engine/src` holds the small bridge between the page and the engine; `js` holds the interface.

| Folder | Contents |
| --- | --- |
| `js`, `css`, `assets` | The interface: `design.js`, `sim.js`, `draw.js` (wireframe), `scene.js` (launch) |
| `engine` | `engine.jar`, the bridge's source, and `build.sh` to rebuild it |
| `tests` | Checks that the browser's results match desktop Java |

To check the engine, open http://localhost:8790/tests/ and wait for "all passed". It flies all 14 example
rockets and compares them with desktop Java. Add `?starts=10` to restart the engine ten times instead.

## License

GNU General Public License v3.0 or later. See [LICENSE](LICENSE), and [COPYRIGHT](COPYRIGHT) for the
third-party code. Built with CheerpJ.
