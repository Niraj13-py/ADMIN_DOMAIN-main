## Frontend components documentation (`frontend/src`)

This document covers the **public React components** (pages + shared layout) and the **UI component library** under `frontend/src/components/ui`.

---

## Application entry points

### `main.tsx`

- Creates the React root and renders:
  - `<ErrorBoundary>`
    - `<App />`

### `App.tsx` (routing)

Routes are defined with `react-router-dom`.

- **Public routes**
  - `/login` → `pages/Login`
  - `/test` → `pages/TestPage`
  - `/` → redirects to `/login`
- **Protected routes** (wrapped by `components/ProtectedRoute` + `components/Layout`)
  - `/dashboard` → `pages/Dashboard`
  - `/inventory/catalog` → `pages/inventory/CatalogManagement`
  - `/inventory/products` → `pages/inventory/ProductInventory`
  - `/inventory/remove-product` → `pages/inventory/RemoveProduct`
  - `/monitoring/stock-levels` → `pages/monitoring/StockLevels`
  - `/monitoring/low-stock-alerts` → `pages/monitoring/LowStockAlerts`
  - `/monitoring/expiry-tracking` → `pages/monitoring/ExpiryTracking`
  - `/compliance/validate-prescription` → `pages/compliance/ValidatePrescription`
  - `/compliance/check-docs` → `pages/compliance/CheckDocs`
  - `/orders/approvals` → `pages/orders/Approvals`
  - `/orders/payment-terms` → `pages/orders/PaymentTerms`
  - `/orders/support-tickets` → `pages/orders/SupportTickets`
  - `/reports/generate` → `pages/reports/GenerateReports`
  - `/reports/export` → `pages/reports/ExportData`
  - `/reports/powerbi` → `pages/reports/PowerBI`
  - `/settings` → `pages/Settings`
  - `/user-approval` → `pages/UserApproval`

Redirects:

- `/inventory/add-product` → redirects to `/inventory/catalog`
- `/inventory/view-product` → redirects to `/inventory/products`
- `/inventory/update-stock` → redirects to `/inventory/products`

---

## Shared components (`frontend/src/components/*`)

### `Layout`

File: `frontend/src/components/Layout.tsx`

- Wraps all protected pages with:
  - `Header` (fixed)
  - `Sidebar` (collapsible)
  - `Footer` (shifts based on sidebar collapse)
  - A `main` content area receiving `children`

Usage (as done in `App.tsx`):

```tsx
import Layout from "../components/Layout";

<Layout>
  <Dashboard />
</Layout>
```

### `ProtectedRoute`

File: `frontend/src/components/ProtectedRoute.tsx`

- Currently **bypasses authentication** and simply renders `children`.
- Auth redirect logic is present but commented out.

### `Header`

File: `frontend/src/components/Header.tsx`

- Provides top navigation, a search input, a notifications icon, and a user dropdown.
- Calls `authService.logout()` and navigates to `/login` on logout.

> Note: `authService` expects `/api/auth/*` endpoints, which are not implemented in the backend in this repository (see `docs/frontend-services.md`).

### `Sidebar`

File: `frontend/src/components/Sidebar.tsx`

Props:

- **collapsed**: boolean
- **onToggle**: `() => void`

Provides the left navigation menu used by `Layout`.

### `Footer`

File: `frontend/src/components/Footer.tsx`

Props:

- **collapsed**: boolean

Renders footer links and shifts its left margin based on sidebar collapse state.

### `ErrorBoundary`

File: `frontend/src/components/ErrorBoundary.tsx`

- A React class component error boundary.
- On error, renders a fallback UI and offers a “Go to Home” button (redirects to `/`).

### `ImageWithFallback`

File: `frontend/src/components/figma/ImageWithFallback.tsx`

- `export function ImageWithFallback(props: React.ImgHTMLAttributes<HTMLImageElement>)`
- Displays an inline placeholder SVG when the image fails to load.

Usage:

```tsx
import { ImageWithFallback } from "../components/figma/ImageWithFallback";

<ImageWithFallback src="https://example.invalid/image.png" alt="Product" className="h-10 w-10" />
```

---

## Pages (`frontend/src/pages/*`)

Pages are `export default function ...()` components and are mounted by `App.tsx` routes.

Common patterns you’ll see in pages:

- **Data fetching** via service modules under `frontend/src/sevices/*`
- **Local UI state** via `useState`
- **On-mount / reactive fetching** via `useEffect`

Examples:

- `pages/Dashboard.tsx` uses `dashboardService.getDashboard(...)` and renders summary cards, stock table, alerts, and expiry info.
- `pages/inventory/CatalogManagement.tsx` uses `productService.getAll(...)` and maps backend `Product` into a display-specific shape.

---

## UI kit (`frontend/src/components/ui/*`)

These components are reusable building blocks (many are wrappers around Radix UI primitives with Tailwind styling).

### Imports

The codebase imports UI components with relative paths, for example:

```tsx
import { Button } from "../components/ui/button";
import { Input } from "../components/ui/input";
import { Label } from "../components/ui/label";
```

### Utility exports

- **Classname helper**: `frontend/src/components/ui/utils.ts`
  - `export function cn(...inputs)`
- **Mobile breakpoint hook**: `frontend/src/components/ui/use-mobile.ts`
  - `export function useIsMobile()`

### Component exports (by file)

The following files export the public UI components you can import and use:

- `accordion.tsx`: `Accordion`, `AccordionItem`, `AccordionTrigger`, `AccordionContent`
- `alert-dialog.tsx`: `AlertDialog`, `AlertDialogPortal`, `AlertDialogOverlay`, `AlertDialogTrigger`, `AlertDialogContent`, `AlertDialogHeader`, `AlertDialogFooter`, `AlertDialogTitle`, `AlertDialogDescription`, `AlertDialogAction`, `AlertDialogCancel`
- `alert.tsx`: `Alert`, `AlertTitle`, `AlertDescription`
- `aspect-ratio.tsx`: `AspectRatio`
- `avatar.tsx`: `Avatar`, `AvatarImage`, `AvatarFallback`
- `badge.tsx`: `Badge`, `badgeVariants`
- `breadcrumb.tsx`: `Breadcrumb`, `BreadcrumbList`, `BreadcrumbItem`, `BreadcrumbLink`, `BreadcrumbPage`, `BreadcrumbSeparator`, `BreadcrumbEllipsis`
- `button.tsx`: `Button`, `buttonVariants`
- `calendar.tsx`: `Calendar`
- `card.tsx`: `Card`, `CardHeader`, `CardFooter`, `CardTitle`, `CardAction`, `CardDescription`, `CardContent`
- `carousel.tsx`: `Carousel` (+ `type CarouselApi`), `CarouselContent`, `CarouselItem`, `CarouselPrevious`, `CarouselNext`
- `chart.tsx`: `ChartContainer`, `ChartTooltip`, `ChartTooltipContent`, `ChartLegend`, `ChartLegendContent`, `ChartStyle` (and `export type ChartConfig`)
- `checkbox.tsx`: `Checkbox`
- `collapsible.tsx`: `Collapsible`, `CollapsibleTrigger`, `CollapsibleContent`
- `command.tsx`: `Command`, `CommandDialog`, `CommandInput`, `CommandList`, `CommandEmpty`, `CommandGroup`, `CommandItem`, `CommandShortcut`, `CommandSeparator`
- `context-menu.tsx`: `ContextMenu`, `ContextMenuTrigger`, `ContextMenuContent`, `ContextMenuItem`, `ContextMenuCheckboxItem`, `ContextMenuRadioItem`, `ContextMenuLabel`, `ContextMenuSeparator`, `ContextMenuShortcut`, `ContextMenuGroup`, `ContextMenuPortal`, `ContextMenuSub`, `ContextMenuSubContent`, `ContextMenuSubTrigger`, `ContextMenuRadioGroup`
- `dialog.tsx`: `Dialog`, `DialogClose`, `DialogContent`, `DialogDescription`, `DialogFooter`, `DialogHeader`, `DialogOverlay`, `DialogPortal`, `DialogTitle`, `DialogTrigger`
- `drawer.tsx`: `Drawer`, `DrawerPortal`, `DrawerOverlay`, `DrawerTrigger`, `DrawerClose`, `DrawerContent`, `DrawerHeader`, `DrawerFooter`, `DrawerTitle`, `DrawerDescription`
- `dropdown-menu.tsx`: `DropdownMenu`, `DropdownMenuPortal`, `DropdownMenuTrigger`, `DropdownMenuContent`, `DropdownMenuGroup`, `DropdownMenuLabel`, `DropdownMenuItem`, `DropdownMenuCheckboxItem`, `DropdownMenuRadioGroup`, `DropdownMenuRadioItem`, `DropdownMenuSeparator`, `DropdownMenuShortcut`, `DropdownMenuSub`, `DropdownMenuSubTrigger`, `DropdownMenuSubContent`
- `form.tsx`: `useFormField`, `Form`, `FormItem`, `FormLabel`, `FormControl`, `FormDescription`, `FormMessage`, `FormField`
- `hover-card.tsx`: `HoverCard`, `HoverCardTrigger`, `HoverCardContent`
- `input-otp.tsx`: `InputOTP`, `InputOTPGroup`, `InputOTPSlot`, `InputOTPSeparator`
- `input.tsx`: `Input`
- `label.tsx`: `Label`
- `menubar.tsx`: `Menubar`, `MenubarPortal`, `MenubarMenu`, `MenubarTrigger`, `MenubarContent`, `MenubarGroup`, `MenubarSeparator`, `MenubarLabel`, `MenubarItem`, `MenubarShortcut`, `MenubarCheckboxItem`, `MenubarRadioGroup`, `MenubarRadioItem`, `MenubarSub`, `MenubarSubTrigger`, `MenubarSubContent`
- `navigation-menu.tsx`: `NavigationMenu`, `NavigationMenuList`, `NavigationMenuItem`, `NavigationMenuContent`, `NavigationMenuTrigger`, `NavigationMenuLink`, `NavigationMenuIndicator`, `NavigationMenuViewport`, `navigationMenuTriggerStyle`
- `pagination.tsx`: `Pagination`, `PaginationContent`, `PaginationLink`, `PaginationItem`, `PaginationPrevious`, `PaginationNext`, `PaginationEllipsis`
- `popover.tsx`: `Popover`, `PopoverTrigger`, `PopoverContent`, `PopoverAnchor`
- `progress.tsx`: `Progress`
- `radio-group.tsx`: `RadioGroup`, `RadioGroupItem`
- `resizable.tsx`: `ResizablePanelGroup`, `ResizablePanel`, `ResizableHandle`
- `scroll-area.tsx`: `ScrollArea`, `ScrollBar`
- `select.tsx`: `Select`, `SelectContent`, `SelectGroup`, `SelectItem`, `SelectLabel`, `SelectScrollDownButton`, `SelectScrollUpButton`, `SelectSeparator`, `SelectTrigger`, `SelectValue`
- `separator.tsx`: `Separator`
- `sheet.tsx`: `Sheet`, `SheetTrigger`, `SheetClose`, `SheetContent`, `SheetHeader`, `SheetFooter`, `SheetTitle`, `SheetDescription`
- `sidebar.tsx`: `Sidebar`, `SidebarContent`, `SidebarFooter`, `SidebarGroup`, `SidebarGroupAction`, `SidebarGroupContent`, `SidebarGroupLabel`, `SidebarHeader`, `SidebarInput`, `SidebarInset`, `SidebarMenu`, `SidebarMenuAction`, `SidebarMenuBadge`, `SidebarMenuButton`, `SidebarMenuItem`, `SidebarMenuSkeleton`, `SidebarMenuSub`, `SidebarMenuSubButton`, `SidebarMenuSubItem`, `SidebarProvider`, `SidebarRail`, `SidebarSeparator`, `SidebarTrigger`, `useSidebar`
- `skeleton.tsx`: `Skeleton`
- `slider.tsx`: `Slider`
- `sonner.tsx`: `Toaster`
- `switch.tsx`: `Switch`
- `table.tsx`: `Table`, `TableHeader`, `TableBody`, `TableFooter`, `TableHead`, `TableRow`, `TableCell`, `TableCaption`
- `tabs.tsx`: `Tabs`, `TabsList`, `TabsTrigger`, `TabsContent`
- `textarea.tsx`: `Textarea`
- `toggle-group.tsx`: `ToggleGroup`, `ToggleGroupItem`
- `toggle.tsx`: `Toggle`, `toggleVariants`
- `tooltip.tsx`: `Tooltip`, `TooltipTrigger`, `TooltipContent`, `TooltipProvider`

