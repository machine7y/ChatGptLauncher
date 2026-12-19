# Design

## Drawing

16×16 grid, the same in every file; the plugin logo is the toolbar drawing scaled 2.5×.

- Window: `rect 1.25,1.25 13.5×13.5`, stroke 0.5, top edge
  `M1 1.5H15` stroke 1, no fill.
- Knot: centered at (8, 8.25), a little below the middle because of the thicker top edge. One loop is a capsule outline
  `rect x=1 y=-4 width=2.6 height=4.8 rx=1.3`, stroke 0.8, repeated at 0°, 72° … 288°. The offset
  `x=1` keeps a pentagonal hole in the middle and gives the knot the twist of the ChatGPT logo.
  Five loops rather than the six of the original logo: less busy at 16 px. Chosen from rendered
  variants as the one that stays readable at 16 px.

## Colors

- Light theme `#6C707E`: the gray of the IDE's own New UI icons, so the button sits with them.
- Dark theme `#FFFFFF`, as the user asked.

The IntelliJ Platform loads `<name>_dark.svg` next to `<name>.svg` on a dark theme, for both action
icons and `META-INF/pluginIcon.svg`, so no code or `plugin.xml` change is needed.
