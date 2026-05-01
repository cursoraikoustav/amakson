-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create kart_item table
CREATE TABLE IF NOT EXISTS public.kart_item (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    price VARCHAR(50) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Create kart_order table
CREATE TABLE IF NOT EXISTS public.kart_order (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    checkout BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Create kart_order_item table (junction table)
CREATE TABLE IF NOT EXISTS public.kart_order_item (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id UUID NOT NULL,
    item_id UUID NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(order_id, item_id),
    FOREIGN KEY (order_id) REFERENCES public.kart_order(id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES public.kart_item(id) ON DELETE CASCADE
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_kart_order_item_order_id ON public.kart_order_item(order_id);
CREATE INDEX IF NOT EXISTS idx_kart_order_item_item_id ON public.kart_order_item(item_id);
CREATE INDEX IF NOT EXISTS idx_kart_item_title ON public.kart_item(title);
CREATE INDEX IF NOT EXISTS idx_kart_order_checkout ON public.kart_order(checkout);
