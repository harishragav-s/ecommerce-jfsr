// Joins class names and lets later Tailwind classes override earlier ones
// of the same kind (e.g. "w-3/4" + "w-72" -> "w-72"). Replaces clsx + tailwind-merge.

function flatten(input, out) {
  if (!input) return out;
  if (typeof input === "string" || typeof input === "number") {
    out.push(...String(input).split(/\s+/).filter(Boolean));
  } else if (Array.isArray(input)) {
    input.forEach((i) => flatten(i, out));
  } else if (typeof input === "object") {
    Object.keys(input).forEach((k) => input[k] && out.push(k));
  }
  return out;
}

const DISPLAY = /^(block|inline-block|inline|flex|inline-flex|grid|inline-grid|table|contents|hidden)$/;
const POSITION = /^(static|fixed|absolute|relative|sticky)$/;
const TEXT_SIZE = /^text-(xs|sm|base|lg|[0-9]?xl|\[\d.*(px|rem|em)\])$/;
const TEXT_ALIGN = /^text-(left|center|right|justify|start|end)$/;
const FONT_WEIGHT = /^font-(thin|extralight|light|normal|medium|semibold|bold|extrabold|black)$/;
const BORDER_WIDTH = /^border(-[xytrbl])?(-\d+|-\[.+\])?$/;
const PREFIXES = [
  "min-w", "max-w", "min-h", "max-h", "w", "h", "size",
  "px", "py", "pt", "pb", "pl", "pr", "p",
  "mx", "my", "mt", "mb", "ml", "mr", "m",
  "space-x", "space-y", "gap-x", "gap-y", "gap",
  "inset-x", "inset-y", "inset", "top", "bottom", "left", "right", "z",
  "rounded", "shadow", "opacity", "bg", "leading", "tracking",
  "justify", "items", "self", "overflow-x", "overflow-y", "overflow",
  "grid-cols", "col-span", "cursor",
];

function group(cls) {
  const i = cls.lastIndexOf(":");
  const variant = i >= 0 ? cls.slice(0, i + 1) : "";
  const base = cls.slice(i + 1).replace(/^-/, "");
  let key;
  if (DISPLAY.test(base)) key = "display";
  else if (POSITION.test(base)) key = "position";
  else if (TEXT_SIZE.test(base)) key = "text-size";
  else if (TEXT_ALIGN.test(base)) key = "text-align";
  else if (base.startsWith("text-")) key = "text-color";
  else if (FONT_WEIGHT.test(base)) key = "font-weight";
  else if (BORDER_WIDTH.test(base)) key = "border-w" + (base.match(/^border(-[xytrbl])?/)[1] || "");
  else if (base.startsWith("border-")) key = "border-color";
  else if (/^flex-(row|col)(-reverse)?$/.test(base)) key = "flex-dir";
  else key = PREFIXES.find((p) => base === p || base.startsWith(p + "-"));
  return key ? variant + key : null;
}

export function cn(...inputs) {
  const classes = flatten(inputs, []);
  const seen = new Set();
  const result = [];
  for (let i = classes.length - 1; i >= 0; i--) {
    const key = group(classes[i]);
    if (key) {
      if (seen.has(key)) continue;
      seen.add(key);
    }
    result.unshift(classes[i]);
  }
  return result.join(" ");
}
